package com.k8smock.controller;

import com.k8smock.ha.HAManager;
import com.k8smock.model.*;
import com.k8smock.store.ResourceStore;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Logger;

public class ControllerManager {
    private static final Logger LOG = Logger.getLogger(ControllerManager.class.getName());

    private final ResourceStore store;
    private final HAManager.ComponentHA haManager;
    private final int replicaId;
    private final AtomicBoolean isLeader = new AtomicBoolean(false);
    private final AtomicBoolean isActive = new AtomicBoolean(false);
    private final ScheduledExecutorService executor = Executors.newScheduledThreadPool(2);
    private final int reconcileInterval;
    private final int leaderCheckInterval;

    public ControllerManager(int replicaId, ResourceStore store, HAManager.ComponentHA haManager,
                             int reconcileInterval, int leaderCheckInterval) {
        this.reconcileInterval = reconcileInterval;
        this.leaderCheckInterval = leaderCheckInterval;
        this.replicaId = replicaId;
        this.store = store;
        this.haManager = haManager;

        if (haManager != null) {
            HAManager.ReplicaInfo leader = haManager.getLeader();
            boolean leaderFlag = (leader != null && leader.getId() == replicaId);
            isLeader.set(leaderFlag);
            isActive.set(leaderFlag);
        } else {
            isLeader.set(true);
            isActive.set(true);
        }
    }

    public void start() {
        String role = isLeader.get() ? "leader" : "follower";
        LOG.info(String.format("[controller-manager-%d] Starting as %s", replicaId, role));

        if (!isLeader.get()) {
            executor.scheduleAtFixedRate(this::watchLeaderChanges, leaderCheckInterval, leaderCheckInterval, TimeUnit.SECONDS);
        } else {
            executor.scheduleAtFixedRate(this::reconcile, 5, reconcileInterval, TimeUnit.SECONDS);
        }
    }

    public void stop() {
        executor.shutdown();
        LOG.info("[controller-manager-" + replicaId + "] Stopped");
    }

    private void watchLeaderChanges() {
        if (haManager == null) return;
        HAManager.ReplicaInfo leader = haManager.getLeader();
        boolean nowLeader = (leader != null && leader.getId() == replicaId);
        boolean wasActive = isActive.get();
        isLeader.set(nowLeader);
        isActive.set(nowLeader);

        if (nowLeader && !wasActive) {
            LOG.info(String.format("[controller-manager-%d] Became leader", replicaId));
        } else if (!nowLeader && wasActive) {
            LOG.info(String.format("[controller-manager-%d] Lost leadership", replicaId));
        }
    }

    private void reconcile() {
        if (!isActive.get()) return;
        reconcileDeployments();
        reconcileNodes();
    }

    // --- Deployment reconciler ---
    private void reconcileDeployments() {
        for (String ns : getNamespaces()) {
            List<Object> deployments = store.list("deployments", ns);
            for (Object d : deployments) {
                reconcileOneDeployment((Deployment) d);
            }
        }
    }

    private void reconcileOneDeployment(Deployment deploy) {
        List<Object> pods = store.list("pods", deploy.getMetadata().getNamespace());
        List<Pod> matching = new ArrayList<>();
        Map<String, String> selector = deploy.getSpec().getSelector();
        for (Object p : pods) {
            Pod pod = (Pod) p;
            if (selector != null && matchLabels(pod.getMetadata().getLabels(), selector)) {
                matching.add(pod);
            }
        }

        int current = matching.size();
        int desired = deploy.getSpec().getReplicas();

        if (current < desired) {
            int diff = desired - current;
            for (int i = 0; i < diff; i++) {
                createPodForDeployment(deploy);
            }
            LOG.info(String.format("[controller] Scaled up %s/%s: %d -> %d",
                    deploy.getMetadata().getNamespace(), deploy.getMetadata().getName(), current, desired));
        } else if (current > desired) {
            int diff = current - desired;
            for (int i = 0; i < diff && i < matching.size(); i++) {
                Pod pod = matching.get(i);
                try { store.delete("pods", pod.getMetadata().getNamespace(), pod.getMetadata().getName()); }
                catch (RuntimeException ignored) {}
            }
            LOG.info(String.format("[controller] Scaled down %s/%s: %d -> %d",
                    deploy.getMetadata().getNamespace(), deploy.getMetadata().getName(), current, desired));
        }

        deploy.getStatus().setReplicas(desired);
        deploy.getStatus().setReadyReplicas(Math.min(current, desired));
        deploy.getStatus().setAvailableReplicas(Math.min(current, desired));
        deploy.getStatus().setUnavailableReplicas(Math.max(0, desired - current));
        try { store.update("deployments", deploy.getMetadata().getNamespace(), deploy.getMetadata().getName(), deploy); }
        catch (RuntimeException ignored) {}
    }

    private void createPodForDeployment(Deployment deploy) {
        Pod pod = new Pod();
        pod.getMetadata().setName(deploy.getMetadata().getName() + "-" + (System.currentTimeMillis() % 100000));
        pod.getMetadata().setNamespace(deploy.getMetadata().getNamespace());
        pod.getMetadata().setCreationTimestamp(Instant.now());
        pod.getMetadata().getLabels().putAll(deploy.getSpec().getTemplate().getMetadata().getLabels());
        pod.setSpec(deploy.getSpec().getTemplate().getSpec());
        pod.getStatus().setPhase("Pending");
        try { store.create("pods", pod.getMetadata().getNamespace(), pod.getMetadata().getName(), pod); }
        catch (RuntimeException ignored) {}
    }

    private boolean matchLabels(Map<String, String> podLabels, Map<String, String> selector) {
        if (selector == null || selector.isEmpty()) return false;
        if (podLabels == null) return false;
        for (Map.Entry<String, String> e : selector.entrySet()) {
            if (!e.getValue().equals(podLabels.get(e.getKey()))) return false;
        }
        return true;
    }

    // --- Node controller ---
    private void reconcileNodes() {
        List<Object> nodes = store.listAll("nodes");
        for (Object n : nodes) {
            Node node = (Node) n;
            for (Node.NodeCondition cond : node.getStatus().getConditions()) {
                if ("Ready".equals(cond.getType()) && cond.getLastHeartbeatTime() != null) {
                    long since = Instant.now().getEpochSecond() - cond.getLastHeartbeatTime().getEpochSecond();
                    if (since > 90) {
                        node.getStatus().setPhase("NotReady");
                        try { store.update("nodes", "", node.getMetadata().getName(), node); }
                        catch (RuntimeException ignored) {}
                        LOG.info("[controller] Node " + node.getMetadata().getName() + " marked NotReady");
                    }
                }
            }
        }
    }

    private List<String> getNamespaces() {
        List<String> namespaces = new ArrayList<>();
        namespaces.add("default");
        for (Object ns : store.listAll("namespaces")) {
            @SuppressWarnings("unchecked")
            Map<String, Object> nsMap = (Map<String, Object>) ns;
            namespaces.add((String) nsMap.get("name"));
        }
        return namespaces;
    }

    public boolean isLeader() { return isLeader.get(); }
}

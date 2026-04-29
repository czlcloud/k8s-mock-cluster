package com.k8smock.node;

import com.k8smock.config.ClusterConfig;
import com.k8smock.model.Node;
import com.k8smock.model.Pod;
import com.k8smock.store.ResourceStore;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Logger;

public class Kubelet {
    private static final Logger LOG = Logger.getLogger(Kubelet.class.getName());

    private final ClusterConfig.NodeConfig nodeConfig;
    private final ResourceStore store;
    private final Node node;
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);
    private final ConcurrentHashMap<String, Pod> managedPods = new ConcurrentHashMap<>();
    private final AtomicInteger podIPCounter = new AtomicInteger(1);
    private final int heartbeatInterval;

    public Kubelet(ClusterConfig.NodeConfig cfg, ResourceStore store, int heartbeatInterval) {
        this.nodeConfig = cfg;
        this.store = store;
        this.heartbeatInterval = heartbeatInterval;

        this.node = new Node();
        node.getMetadata().setName(cfg.getName());
        node.getMetadata().setUid("uid-" + cfg.getName() + "-" + System.currentTimeMillis());
        node.getMetadata().setCreationTimestamp(Instant.now());
        if (cfg.getLabels() != null) {
            node.getMetadata().getLabels().putAll(cfg.getLabels());
        }
        node.getMetadata().getLabels().put("kubernetes.io/hostname", cfg.getName());
        node.getMetadata().getLabels().put("node-role.kubernetes.io/" + cfg.getRole(), "");

        node.getSpec().setRole(cfg.getRole());
        node.getSpec().setIp(cfg.getIp());
        node.getSpec().getCapacity().put("cpu", "4");
        node.getSpec().getCapacity().put("memory", "8Gi");
        node.getSpec().getCapacity().put("pods", "110");
        node.getSpec().getAllocatable().put("cpu", "3800m");
        node.getSpec().getAllocatable().put("memory", "7.5Gi");

        node.getStatus().setPhase("Running");
        node.getStatus().getAddresses().add(new Node.NodeAddress("InternalIP", cfg.getIp()));
        node.getStatus().getAddresses().add(new Node.NodeAddress("Hostname", cfg.getName()));
    }

    public void start() {
        try {
            store.create("nodes", "", node.getMetadata().getName(), node);
        } catch (RuntimeException e) {
            LOG.warning("[kubelet-" + nodeConfig.getName() + "] Node exists: " + e.getMessage());
            try { store.update("nodes", "", node.getMetadata().getName(), node); }
            catch (RuntimeException ignored) {}
        }

        // 心跳循环
        scheduler.scheduleAtFixedRate(this::sendHeartbeat, 5, heartbeatInterval, TimeUnit.SECONDS);
        // Pod状态同步
        scheduler.scheduleAtFixedRate(this::syncPodStatuses, 7, heartbeatInterval / 2, TimeUnit.SECONDS);

        LOG.info(String.format("[kubelet-%s] Started on %s (role: %s)",
                nodeConfig.getName(), nodeConfig.getIp(), nodeConfig.getRole()));
    }

    public void stop() {
        scheduler.shutdown();
        LOG.info("[kubelet-" + nodeConfig.getName() + "] Stopped");
    }

    private void sendHeartbeat() {
        Instant now = Instant.now();
        synchronized (node) {
            node.getStatus().getConditions().clear();
            node.getStatus().getConditions().add(cond("Ready", "True", now, "KubeletReady", "posting ready status"));
            node.getStatus().getConditions().add(cond("MemoryPressure", "False", now, "KubeletHasSufficientMemory", ""));
            node.getStatus().getConditions().add(cond("DiskPressure", "False", now, "KubeletHasNoDiskPressure", ""));
            node.getStatus().getConditions().add(cond("PIDPressure", "False", now, "KubeletHasSufficientPID", ""));

            try { store.update("nodes", "", node.getMetadata().getName(), node); }
            catch (RuntimeException e) {
                try { store.create("nodes", "", node.getMetadata().getName(), node); }
                catch (RuntimeException ignored) {}
            }
        }
    }

    private Node.NodeCondition cond(String type, String status, Instant now, String reason, String msg) {
        Node.NodeCondition c = new Node.NodeCondition();
        c.setType(type); c.setStatus(status);
        c.setLastHeartbeatTime(now); c.setLastTransitionTime(now);
        c.setReason(reason); c.setMessage(msg);
        return c;
    }

    private void syncPodStatuses() {
        for (Pod pod : managedPods.values()) {
            if ("Pending".equals(pod.getStatus().getPhase())) {
                Instant now = Instant.now();
                pod.getStatus().setPhase("Running");
                pod.getStatus().setPodIP("10.244." + (new Random().nextInt(255)) + "." + podIPCounter.getAndIncrement());
                pod.getStatus().setHostIP(nodeConfig.getIp());
                pod.getStatus().setStartTime(now);

                try { store.update("pods", pod.getMetadata().getNamespace(), pod.getMetadata().getName(), pod); }
                catch (RuntimeException e) {
                    LOG.warning("[kubelet-" + nodeConfig.getName() + "] Failed update pod: " + e.getMessage());
                }
            }
        }
    }

    public void assignPod(Pod pod) {
        pod.getSpec().setNodeName(nodeConfig.getName());
        managedPods.put(pod.getMetadata().getNamespace() + "/" + pod.getMetadata().getName(), pod);
        LOG.info(String.format("[kubelet-%s] Pod %s/%s assigned", nodeConfig.getName(),
                pod.getMetadata().getNamespace(), pod.getMetadata().getName()));
    }

    public void setNotReady() {
        synchronized (node) {
            node.getStatus().setPhase("NotReady");
            for (Node.NodeCondition cond : node.getStatus().getConditions()) {
                if ("Ready".equals(cond.getType())) {
                    cond.setStatus("False");
                    cond.setReason("KubeletNotReady");
                    cond.setMessage("simulated node failure");
                }
            }
        }
    }

    public void setReady() {
        synchronized (node) {
            node.getStatus().setPhase("Running");
        }
    }

    public Node getNode() { return node; }
    public String getName() { return nodeConfig.getName(); }
}

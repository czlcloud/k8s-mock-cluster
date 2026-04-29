package com.k8smock.scheduler;

import com.k8smock.ha.HAManager;
import com.k8smock.model.Node;
import com.k8smock.model.Pod;
import com.k8smock.store.ResourceStore;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Logger;

public class Scheduler {
    private static final Logger LOG = Logger.getLogger(Scheduler.class.getName());

    private final ResourceStore store;
    private final HAManager.ComponentHA haManager;
    private final int replicaId;
    private final AtomicBoolean isLeader = new AtomicBoolean(false);
    private final AtomicBoolean isActive = new AtomicBoolean(false);
    private final ScheduledExecutorService executor = Executors.newScheduledThreadPool(2);
    private final AtomicInteger totalScheduled = new AtomicInteger(0);
    private final Random rand = new Random();
    private final int scheduleInterval;
    private final int leaderCheckInterval;

    public Scheduler(int replicaId, ResourceStore store, HAManager.ComponentHA haManager,
                     int scheduleInterval, int leaderCheckInterval) {
        this.scheduleInterval = scheduleInterval;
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
        LOG.info(String.format("[scheduler-%d] Starting as %s", replicaId, role));

        if (!isLeader.get()) {
            executor.scheduleAtFixedRate(this::watchLeaderChanges, leaderCheckInterval, leaderCheckInterval, TimeUnit.SECONDS);
        } else {
            executor.scheduleAtFixedRate(this::scheduleLoop, 3, scheduleInterval, TimeUnit.SECONDS);
        }
    }

    public void stop() {
        executor.shutdown();
        LOG.info(String.format("[scheduler-%d] Stopped (scheduled: %d)", replicaId, totalScheduled.get()));
    }

    private void watchLeaderChanges() {
        if (haManager == null) return;
        HAManager.ReplicaInfo leader = haManager.getLeader();
        boolean nowLeader = (leader != null && leader.getId() == replicaId);
        boolean wasActive = isActive.get();

        if (nowLeader && !wasActive) {
            isLeader.set(true);
            isActive.set(true);
            LOG.info(String.format("[scheduler-%d] Became leader", replicaId));
            executor.scheduleAtFixedRate(this::scheduleLoop, 0, 5, TimeUnit.SECONDS);
        } else if (!nowLeader && wasActive) {
            isLeader.set(false);
            isActive.set(false);
            LOG.info(String.format("[scheduler-%d] Lost leadership", replicaId));
        }
    }

    private void scheduleLoop() {
        if (!isActive.get()) return;

        List<Object> nodes = store.listAll("nodes");
        List<Node> workerNodes = new ArrayList<>();
        for (Object n : nodes) {
            Node node = (Node) n;
            if ("worker".equals(node.getSpec().getRole()) && "Running".equals(node.getStatus().getPhase())) {
                workerNodes.add(node);
            }
        }
        if (workerNodes.isEmpty()) return;

        for (String ns : getNamespaces()) {
            List<Object> pods = store.list("pods", ns);
            for (Object p : pods) {
                Pod pod = (Pod) p;
                if (pod.getSpec().getNodeName() == null ||
                        pod.getSpec().getNodeName().isEmpty() &&
                                "Pending".equals(pod.getStatus().getPhase())) {
                    schedulePod(pod, workerNodes);
                }
            }
        }
    }

    private void schedulePod(Pod pod, List<Node> nodes) {
        Node selected = nodes.get(rand.nextInt(nodes.size()));
        pod.getSpec().setNodeName(selected.getMetadata().getName());

        try {
            store.update("pods", pod.getMetadata().getNamespace(), pod.getMetadata().getName(), pod);
            int total = totalScheduled.incrementAndGet();
            LOG.info(String.format("[scheduler-%d] Pod %s/%s -> %s (total: %d)",
                    replicaId, pod.getMetadata().getNamespace(), pod.getMetadata().getName(),
                    selected.getMetadata().getName(), total));
        } catch (RuntimeException e) {
            LOG.warning("[scheduler-" + replicaId + "] Failed: " + e.getMessage());
        }
    }

    private List<String> getNamespaces() {
        List<String> namespaces = new ArrayList<>();
        namespaces.add("default");
        for (Object ns : store.listAll("namespaces")) {
            @SuppressWarnings("unchecked")
            java.util.Map<String, Object> nsMap = (java.util.Map<String, Object>) ns;
            namespaces.add((String) nsMap.get("name"));
        }
        return namespaces;
    }

    public boolean isLeader() { return isLeader.get(); }
    public AtomicInteger getTotalScheduled() { return totalScheduled; }
}

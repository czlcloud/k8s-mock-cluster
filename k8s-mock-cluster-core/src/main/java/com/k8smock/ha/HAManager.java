package com.k8smock.ha;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

/**
 * 集群高可用管理
 * 支持三种模式：
 * - active-standby: 主备模式
 * - active-active: 双活模式
 * - leader-election: 选主模式
 */
public class HAManager {
    private static final Logger LOG = Logger.getLogger(HAManager.class.getName());

    public enum HAMode { ACTIVE_STANDBY, ACTIVE_ACTIVE, LEADER_ELECTION }
    public enum ReplicaRole { PRIMARY, STANDBY, ACTIVE, LEADER, FOLLOWER }

    public static class ReplicaInfo {
        private int id;
        private ReplicaRole role;
        private int port;
        private String ip;
        private boolean healthy = true;
        private Instant startTime = Instant.now();

        public ReplicaInfo() {}
        public ReplicaInfo(int id, ReplicaRole role) {
            this.id = id; this.role = role;
        }
        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
        public ReplicaRole getRole() { return role; }
        public void setRole(ReplicaRole role) { this.role = role; }
        public int getPort() { return port; }
        public void setPort(int port) { this.port = port; }
        public String getIp() { return ip; }
        public void setIp(String ip) { this.ip = ip; }
        public boolean isHealthy() { return healthy; }
        public void setHealthy(boolean h) { this.healthy = h; }
        public Instant getStartTime() { return startTime; }
    }

    public static class ComponentHA {
        private final String componentType;
        private final HAMode mode;
        private final int totalReplicas;
        private final List<ReplicaInfo> replicas = new ArrayList<>();
        private volatile int leaderId;
        private final ScheduledExecutorService elector = Executors.newSingleThreadScheduledExecutor();
        private final Random rand = new Random();

        public ComponentHA(String componentType, HAMode mode, int totalReplicas) {
            this.componentType = componentType;
            this.mode = mode;
            this.totalReplicas = totalReplicas;

            for (int i = 0; i < totalReplicas; i++) {
                ReplicaRole role = initRole(i);
                replicas.add(new ReplicaInfo(i + 1, role));
            }

            if (mode == HAMode.LEADER_ELECTION) {
                leaderId = 1;
                replicas.get(0).setRole(ReplicaRole.LEADER);
                elector.scheduleAtFixedRate(this::electNewLeader, 15, 15, TimeUnit.SECONDS);
            }
        }

        private ReplicaRole initRole(int index) {
            switch (mode) {
                case ACTIVE_STANDBY:  return (index == 0) ? ReplicaRole.PRIMARY : ReplicaRole.STANDBY;
                case ACTIVE_ACTIVE:   return ReplicaRole.ACTIVE;
                case LEADER_ELECTION: return (index == 0) ? ReplicaRole.LEADER : ReplicaRole.FOLLOWER;
                default:              return ReplicaRole.ACTIVE;
            }
        }

        private void electNewLeader() {
            if (rand.nextDouble() > 0.1 || totalReplicas <= 1) return; // 10%概率触发切换
            List<Integer> candidates = new ArrayList<>();
            for (ReplicaInfo r : replicas) {
                if (r.isHealthy() && r.getId() != leaderId) candidates.add(r.getId());
            }
            if (candidates.isEmpty()) return;

            int newLeader = candidates.get(rand.nextInt(candidates.size()));
            for (ReplicaInfo r : replicas) {
                if (r.getId() == leaderId) r.setRole(ReplicaRole.FOLLOWER);
                if (r.getId() == newLeader) r.setRole(ReplicaRole.LEADER);
            }
            leaderId = newLeader;
            LOG.info(String.format("[HA-%s] New leader: replica-%d", componentType, newLeader));
        }

        public ReplicaInfo getLeader() {
            for (ReplicaInfo r : replicas) {
                if (r.getRole() == ReplicaRole.LEADER || r.getRole() == ReplicaRole.PRIMARY) return r;
            }
            return replicas.isEmpty() ? null : replicas.get(0);
        }

        public int getHealthyCount() {
            int count = 0;
            for (ReplicaInfo r : replicas) if (r.isHealthy()) count++;
            return count;
        }

        public void setPort(int replicaId, int port) {
            int idx = replicaId - 1;
            if (idx >= 0 && idx < replicas.size()) replicas.get(idx).setPort(port);
        }

        public List<ReplicaInfo> getReplicas() { return Collections.unmodifiableList(replicas); }
        public String getComponentType() { return componentType; }
        public HAMode getMode() { return mode; }
        public int getTotalReplicas() { return totalReplicas; }

        public String summary() {
            int healthy = getHealthyCount();
            StringBuilder sb = new StringBuilder();
            sb.append(String.format("[%s] %s | %d/%d healthy", componentType, mode, healthy, totalReplicas));
            for (ReplicaInfo r : replicas) {
                sb.append(String.format(" | replica-%d(%s %s)", r.getId(), r.getRole(), r.isHealthy() ? "ok" : "down"));
            }
            return sb.toString();
        }

        public void stop() { elector.shutdown(); }
    }

    // ========================

    private final ConcurrentHashMap<String, ComponentHA> components = new ConcurrentHashMap<>();

    public ComponentHA register(String compType, HAMode mode, int replicas) {
        ComponentHA comp = new ComponentHA(compType, mode, replicas);
        components.put(compType, comp);
        return comp;
    }

    public ComponentHA get(String compType) {
        return components.get(compType);
    }

    public Map<String, Object> clusterStatus() {
        Map<String, Object> status = new LinkedHashMap<>();
        components.forEach((type, comp) -> {
            Map<String, Object> detail = new LinkedHashMap<>();
            detail.put("mode", comp.getMode().toString());
            detail.put("replicas", comp.getTotalReplicas());
            detail.put("healthy", comp.getHealthyCount());
            status.put(type, detail);
        });
        return status;
    }

    public void shutdown() {
        components.values().forEach(ComponentHA::stop);
    }
}

package com.k8smock.cluster;

import com.k8smock.config.ClusterConfig;
import com.k8smock.controller.ControllerManager;
import com.k8smock.ha.HAManager;
import com.k8smock.node.Kubelet;
import com.k8smock.scheduler.Scheduler;
import com.k8smock.store.EtcdStore;
import com.k8smock.store.MysqlStore;
import com.k8smock.store.ResourceStore;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

/**
 * 单集群实例 — 封装一个完整K8s集群的生命周期
 * 替代原 Cluster.java 的单例模式
 */
public class ClusterInstance {
    private static final Logger LOG = Logger.getLogger(ClusterInstance.class.getName());

    private final String name;
    private final ClusterConfig config;
    private final ResourceStore store;
    private final HAManager haManager;

    private final List<ControllerManager> controllers = new ArrayList<>();
    private final List<Scheduler> schedulers = new ArrayList<>();
    private final Map<String, Kubelet> kubelets = new ConcurrentHashMap<>();

    private volatile boolean started = false;
    private final ScheduledExecutorService monitor = Executors.newSingleThreadScheduledExecutor();

    public ClusterInstance(String name, ClusterConfig config) {
        this.name = name;
        this.config = config;
        this.store = createStore(config);
        this.haManager = new HAManager();
    }

    private ResourceStore createStore(ClusterConfig cfg) {
        ClusterConfig.StorageConfig sc = cfg.getStorage();
        if (sc != null && "mysql".equalsIgnoreCase(sc.getBackend())) {
            MysqlStore ms = new MysqlStore();
            ClusterConfig.MysqlConfig mc = sc.getMysql();
            Map<String, Object> mysqlConfig = new HashMap<>();
            mysqlConfig.put("host", mc.getHost());
            mysqlConfig.put("port", mc.getPort());
            mysqlConfig.put("database", mc.getDatabase());
            mysqlConfig.put("username", mc.getUsername());
            mysqlConfig.put("password", mc.getPassword());
            mysqlConfig.put("poolSize", mc.getPoolSize());
            mysqlConfig.put("maxLifetime", mc.getMaxLifetime());
            mysqlConfig.put("connectionTimeout", mc.getConnectionTimeout());
            mysqlConfig.put("tablePrefix", mc.getTablePrefix());
            mysqlConfig.put("clusterName", name);
            ms.init(mysqlConfig);
            return ms;
        }
        return new EtcdStore();
    }

    public void start() throws IOException, InterruptedException {
        if (started) return;
        LOG.info("=== Starting Cluster [" + name + "]: " + config.getCluster().getName() + " v" + config.getCluster().getVersion() + " ===");

        initHA();
        try { store.create("namespaces", "", "default", mapOf("name","default","phase","Active")); } catch (Exception ignored) {}

        ClusterConfig.TimingConfig timing = config.getTiming();
        for (ClusterConfig.NodeConfig nc : config.getNodes()) {
            Kubelet k = new Kubelet(nc, store, timing.getHeartbeatInterval());
            kubelets.put(nc.getName(), k);
            k.start();
        }

        ClusterConfig.ComponentConfig cmCfg = config.getControlPlane().getControllerManager();
        HAManager.ComponentHA cmHA = haManager.get("controller-manager");
        for (int i = 0; i < cmCfg.getReplicas(); i++) {
            ControllerManager cm = new ControllerManager(i + 1, store, cmHA,
                    timing.getReconcileInterval(), timing.getLeaderCheckInterval());
            controllers.add(cm); cm.start();
        }

        ClusterConfig.ComponentConfig schCfg = config.getControlPlane().getScheduler();
        HAManager.ComponentHA schHA = haManager.get("scheduler");
        for (int i = 0; i < schCfg.getReplicas(); i++) {
            Scheduler sch = new Scheduler(i + 1, store, schHA,
                    timing.getScheduleInterval(), timing.getLeaderCheckInterval());
            schedulers.add(sch); sch.start();
        }

        started = true;
        printBanner();
        monitor.scheduleAtFixedRate(this::monitorHA, timing.getMonitorInterval(), timing.getMonitorInterval(), TimeUnit.SECONDS);
    }

    public void stop() {
        if (!started) return;
        LOG.info("=== Stopping Cluster [" + name + "] ===");
        monitor.shutdown();
        kubelets.values().forEach(Kubelet::stop);
        schedulers.forEach(Scheduler::stop);
        controllers.forEach(ControllerManager::stop);
        haManager.shutdown();
        store.close();
        started = false;
    }

    private void initHA() {
        ClusterConfig.ControlPlane cp = config.getControlPlane();
        haManager.register("api-server", HAManager.HAMode.valueOf(cp.getApiServer().getHaMode().toUpperCase().replace("-","_")), cp.getApiServer().getReplicas());
        haManager.register("controller-manager", HAManager.HAMode.valueOf(cp.getControllerManager().getHaMode().toUpperCase().replace("-","_")), cp.getControllerManager().getReplicas());
        haManager.register("scheduler", HAManager.HAMode.valueOf(cp.getScheduler().getHaMode().toUpperCase().replace("-","_")), cp.getScheduler().getReplicas());
        haManager.register("etcd", HAManager.HAMode.valueOf(cp.getEtcd().getHaMode().toUpperCase().replace("-","_")), cp.getEtcd().getReplicas());
    }

    private void monitorHA() {
        for (String comp : Arrays.asList("api-server", "controller-manager", "scheduler")) {
            HAManager.ComponentHA ha = haManager.get(comp);
            if (ha != null) LOG.fine("[" + name + " HA] " + ha.summary());
        }
    }

    private void printBanner() {
        ClusterConfig.ControlPlane cp = config.getControlPlane();
        StringBuilder sb = new StringBuilder();
        sb.append("\n╔══════════════════════════════════════════════════════════════╗\n");
        sb.append(String.format("║  Cluster: %-48s ║\n", name + " (" + config.getCluster().getVersion() + ")"));
        sb.append(String.format("║  Nodes: %-50d ║\n", config.getNodes().size()));
        sb.append(String.format("║  Store: %-50s ║\n", store.getClass().getSimpleName()));
        sb.append("╚══════════════════════════════════════════════════════════════╝");
        LOG.info(sb.toString());
    }

    private Map<String, Object> mapOf(String k1, Object v1, String k2, Object v2) {
        Map<String, Object> m = new HashMap<>();
        m.put(k1, v1); m.put(k2, v2); return m;
    }

    // getters
    public String getName() { return name; }
    public boolean isStarted() { return started; }
    public ResourceStore getStore() { return store; }
    public ClusterConfig getConfig() { return config; }
    public HAManager getHaManager() { return haManager; }
    public Kubelet getKubelet(String nodeName) { return kubelets.get(nodeName); }
}

package com.k8smock.cluster;

import com.k8smock.config.ClusterConfig;
import com.k8smock.controller.ControllerManager;
import com.k8smock.ha.HAManager;
import com.k8smock.node.Kubelet;
import com.k8smock.scheduler.Scheduler;
import com.k8smock.store.ResourceStore;
import org.springframework.beans.factory.DisposableBean;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

public class Cluster implements DisposableBean {
    private static final Logger LOG = Logger.getLogger(Cluster.class.getName());

    private final ClusterConfig config;
    private final ResourceStore store;
    private final HAManager haManager;

    private final List<ControllerManager> controllers = new ArrayList<>();
    private final List<Scheduler> schedulers = new ArrayList<>();
    private final ConcurrentHashMap<String, Kubelet> kubelets = new ConcurrentHashMap<>();

    private volatile boolean started = false;
    private final ScheduledExecutorService monitor = Executors.newSingleThreadScheduledExecutor();

    public Cluster(ClusterConfig config, ResourceStore store, HAManager haManager) {
        this.config = config;
        this.store = store;
        this.haManager = haManager;
    }

    /** Spring @PostConstruct 自动启动集群 */
    @PostConstruct
    public void start() throws IOException, InterruptedException {
        if (started) throw new IllegalStateException("Cluster already started");

        LOG.info("=== Starting Mock K8s Cluster: " + config.getCluster().getName() + " ===");

        initHA();

        // 创建默认namespace
        try { store.create("namespaces", "", "default",
                mapOf("name", "default", "phase", "Active")); } catch (Exception ignored) {}

        startKubelets();
        startControllers();
        startSchedulers();

        started = true;
        printBanner();

        ClusterConfig.TimingConfig timing = config.getTiming();
        monitor.scheduleAtFixedRate(this::monitorHA, timing.getMonitorInterval(), timing.getMonitorInterval(), TimeUnit.SECONDS);
    }

    @Override
    public void destroy() {
        if (!started) return;
        LOG.info("\n=== Shutting down cluster ===");

        monitor.shutdown();
        kubelets.values().forEach(Kubelet::stop);
        schedulers.forEach(Scheduler::stop);
        controllers.forEach(ControllerManager::stop);
        haManager.shutdown();
        store.close();

        started = false;
        LOG.info("=== Cluster stopped ===");
    }

    /** 兼容旧版 stop() 方法 */
    public void stop() { destroy(); }

    private void initHA() {
        ClusterConfig.ControlPlane cp = config.getControlPlane();

        haManager.register("api-server",
                HAManager.HAMode.valueOf(cp.getApiServer().getHaMode().toUpperCase().replace("-", "_")),
                cp.getApiServer().getReplicas());

        haManager.register("controller-manager",
                HAManager.HAMode.valueOf(cp.getControllerManager().getHaMode().toUpperCase().replace("-", "_")),
                cp.getControllerManager().getReplicas());

        haManager.register("scheduler",
                HAManager.HAMode.valueOf(cp.getScheduler().getHaMode().toUpperCase().replace("-", "_")),
                cp.getScheduler().getReplicas());

        haManager.register("etcd",
                HAManager.HAMode.valueOf(cp.getEtcd().getHaMode().toUpperCase().replace("-", "_")),
                cp.getEtcd().getReplicas());
    }

    private void startKubelets() {
        ClusterConfig.TimingConfig timing = config.getTiming();
        for (ClusterConfig.NodeConfig nc : config.getNodes()) {
            Kubelet k = new Kubelet(nc, store, timing.getHeartbeatInterval());
            kubelets.put(nc.getName(), k);
            k.start();
        }
        LOG.info("[cluster] Kubelets: " + kubelets.size() + " node(s) started");
    }

    private void startControllers() {
        ClusterConfig.ComponentConfig cmCfg = config.getControlPlane().getControllerManager();
        ClusterConfig.TimingConfig timing = config.getTiming();
        HAManager.ComponentHA haComp = haManager.get("controller-manager");

        for (int i = 0; i < cmCfg.getReplicas(); i++) {
            ControllerManager cm = new ControllerManager(i + 1, store, haComp,
                    timing.getReconcileInterval(), timing.getLeaderCheckInterval());
            controllers.add(cm);
            cm.start();
        }
        LOG.info("[cluster] Controller Manager: " + controllers.size() + " replica(s) started");
    }

    private void startSchedulers() {
        ClusterConfig.ComponentConfig schCfg = config.getControlPlane().getScheduler();
        ClusterConfig.TimingConfig timing = config.getTiming();
        HAManager.ComponentHA haComp = haManager.get("scheduler");

        for (int i = 0; i < schCfg.getReplicas(); i++) {
            Scheduler sch = new Scheduler(i + 1, store, haComp,
                    timing.getScheduleInterval(), timing.getLeaderCheckInterval());
            schedulers.add(sch);
            sch.start();
        }
        LOG.info("[cluster] Scheduler: " + schedulers.size() + " replica(s) started");
    }

    private void monitorHA() {
        for (String comp : Arrays.asList("api-server", "controller-manager", "scheduler")) {
            HAManager.ComponentHA ha = haManager.get(comp);
            if (ha != null) LOG.info("[HA-Monitor] " + ha.summary());
        }
    }

    private void printBanner() {
        ClusterConfig.ControlPlane cp = config.getControlPlane();

        StringBuilder sb = new StringBuilder();
        sb.append("\n");
        sb.append("╔══════════════════════════════════════════════════════════════╗\n");
        sb.append(String.format("║  Cluster: %-48s ║\n", config.getCluster().getName()));
        sb.append(String.format("║  Version: %-48s ║\n", config.getCluster().getVersion()));
        sb.append("╠══════════════════════════════════════════════════════════════╣\n");
        sb.append("║  Control Plane:                                            ║\n");
        sb.append(String.format("║    API Server:        %d replica(s) | %-10s | :%d      ║\n",
                cp.getApiServer().getReplicas(), cp.getApiServer().getHaMode(), cp.getApiServer().getPort()));
        sb.append(String.format("║    Controller Mgr:    %d replica(s) | %s        ║\n",
                cp.getControllerManager().getReplicas(), cp.getControllerManager().getHaMode()));
        sb.append(String.format("║    Scheduler:         %d replica(s) | %s        ║\n",
                cp.getScheduler().getReplicas(), cp.getScheduler().getHaMode()));
        sb.append(String.format("║    Etcd:              %d replica(s) | %s       ║\n",
                cp.getEtcd().getReplicas(), cp.getEtcd().getHaMode()));
        sb.append("╠══════════════════════════════════════════════════════════════╣\n");
        sb.append("║  Nodes:                                                     ║\n");
        for (ClusterConfig.NodeConfig n : config.getNodes()) {
            sb.append(String.format("║    %-15s %-15s %-14s ║\n", n.getName(), n.getIp(), n.getRole()));
        }
        sb.append("╚══════════════════════════════════════════════════════════════╝\n");
        LOG.info(sb.toString());
    }

    // getters
    public boolean isStarted() { return started; }
    public ResourceStore getStore() { return store; }
    public HAManager getHaManager() { return haManager; }
    public ClusterConfig getConfig() { return config; }
    public Kubelet getKubelet(String name) { return kubelets.get(name); }

    public List<String> getApiEndpoints() {
        List<String> eps = new ArrayList<>();
        eps.add("http://localhost:" + config.getControlPlane().getApiServer().getPort());
        return eps;
    }

    private java.util.Map<String, Object> mapOf(String k1, Object v1, String k2, Object v2) {
        java.util.Map<String, Object> m = new java.util.HashMap<>();
        m.put(k1, v1); m.put(k2, v2);
        return m;
    }
}

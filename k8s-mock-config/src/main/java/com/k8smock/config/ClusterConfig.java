package com.k8smock.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ClusterConfig {
    private ClusterInfo cluster;
    private List<NodeConfig> nodes = new ArrayList<>();
    private ControlPlane controlPlane;
    private Network network;

    // --- nested config classes ---
    public static class ClusterInfo {
        private String name;
        private String version;
        public String getName() { return name; }
        public void setName(String n) { this.name = n; }
        public String getVersion() { return version; }
        public void setVersion(String v) { this.version = v; }
    }

    public static class NodeConfig {
        private String name;
        private String ip;
        private String role; // control-plane, worker
        private List<TaintConfig> taints;
        private java.util.Map<String, String> labels;

        public String getName() { return name; }
        public void setName(String n) { this.name = n; }
        public String getIp() { return ip; }
        public void setIp(String ip) { this.ip = ip; }
        public String getRole() { return role; }
        public void setRole(String r) { this.role = r; }
        public List<TaintConfig> getTaints() { return taints; }
        public void setTaints(List<TaintConfig> t) { this.taints = t; }
        public java.util.Map<String, String> getLabels() { return labels; }
        public void setLabels(java.util.Map<String, String> l) { this.labels = l; }
    }

    public static class TaintConfig {
        private String key;
        private String value;
        private String effect;
        public String getKey() { return key; }
        public void setKey(String k) { this.key = k; }
        public String getValue() { return value; }
        public void setValue(String v) { this.value = v; }
        public String getEffect() { return effect; }
        public void setEffect(String e) { this.effect = e; }
    }

    public static class ControlPlane {
        @JsonProperty("apiServer")
        private ComponentConfig apiServer;
        @JsonProperty("controllerManager")
        private ComponentConfig controllerManager;
        private ComponentConfig scheduler;
        private EtcdConfig etcd;

        public ComponentConfig getApiServer() { return apiServer; }
        public void setApiServer(ComponentConfig c) { this.apiServer = c; }
        public ComponentConfig getControllerManager() { return controllerManager; }
        public void setControllerManager(ComponentConfig c) { this.controllerManager = c; }
        public ComponentConfig getScheduler() { return scheduler; }
        public void setScheduler(ComponentConfig c) { this.scheduler = c; }
        public EtcdConfig getEtcd() { return etcd; }
        public void setEtcd(EtcdConfig e) { this.etcd = e; }
    }

    public static class ComponentConfig {
        private int replicas = 1;
        private int port;
        private String haMode = "active-standby";
        private LoadBalancer loadBalancer;

        public int getReplicas() { return replicas; }
        public void setReplicas(int r) { this.replicas = r; }
        public int getPort() { return port; }
        public void setPort(int p) { this.port = p; }
        public String getHaMode() { return haMode; }
        public void setHaMode(String m) { this.haMode = m; }
        public LoadBalancer getLoadBalancer() { return loadBalancer; }
        public void setLoadBalancer(LoadBalancer lb) { this.loadBalancer = lb; }
    }

    public static class LoadBalancer {
        private String ip;
        private int port;
        public String getIp() { return ip; }
        public void setIp(String ip) { this.ip = ip; }
        public int getPort() { return port; }
        public void setPort(int p) { this.port = p; }
    }

    public static class EtcdConfig {
        private int replicas = 1;
        private EtcdPorts ports;
        private String haMode = "active-standby";
        private List<EtcdPeer> peers;

        public int getReplicas() { return replicas; }
        public void setReplicas(int r) { this.replicas = r; }
        public EtcdPorts getPorts() { return ports; }
        public void setPorts(EtcdPorts p) { this.ports = p; }
        public String getHaMode() { return haMode; }
        public void setHaMode(String m) { this.haMode = m; }
        public List<EtcdPeer> getPeers() { return peers; }
        public void setPeers(List<EtcdPeer> p) { this.peers = p; }
    }

    public static class EtcdPorts {
        private int client = 2379;
        private int peer = 2380;
        public int getClient() { return client; }
        public void setClient(int c) { this.client = c; }
        public int getPeer() { return peer; }
        public void setPeer(int p) { this.peer = p; }
    }

    public static class EtcdPeer {
        private String name;
        private String ip;
        public String getName() { return name; }
        public void setName(String n) { this.name = n; }
        public String getIp() { return ip; }
        public void setIp(String ip) { this.ip = ip; }
    }

    public static class Network {
        private String podCIDR;
        private String serviceCIDR;
        private String clusterDNS;

        public String getPodCIDR() { return podCIDR; }
        public void setPodCIDR(String c) { this.podCIDR = c; }
        public String getServiceCIDR() { return serviceCIDR; }
        public void setServiceCIDR(String c) { this.serviceCIDR = c; }
        public String getClusterDNS() { return clusterDNS; }
        public void setClusterDNS(String d) { this.clusterDNS = d; }
    }

    public static class StorageConfig {
        private String backend = "memory";
        private MysqlConfig mysql = new MysqlConfig();
        public String getBackend() { return backend; }
        public void setBackend(String b) { this.backend = b; }
        public MysqlConfig getMysql() { return mysql; }
        public void setMysql(MysqlConfig m) { this.mysql = m; }
    }
    public static class MysqlConfig {
        private String host = "localhost";
        private int port = 3306;
        private String database = "k8s_mock";
        private String username = "root";
        private String password = "";
        private int poolSize = 10;
        private int maxLifetime = 1800000;
        private int connectionTimeout = 30000;
        private String tablePrefix = "k8s_";
        public String getHost() { return host; } public void setHost(String h) { this.host = h; }
        public int getPort() { return port; } public void setPort(int p) { this.port = p; }
        public String getDatabase() { return database; } public void setDatabase(String d) { this.database = d; }
        public String getUsername() { return username; } public void setUsername(String u) { this.username = u; }
        public String getPassword() { return password; } public void setPassword(String p) { this.password = p; }
        public int getPoolSize() { return poolSize; } public void setPoolSize(int s) { this.poolSize = s; }
        public int getMaxLifetime() { return maxLifetime; } public void setMaxLifetime(int m) { this.maxLifetime = m; }
        public int getConnectionTimeout() { return connectionTimeout; } public void setConnectionTimeout(int t) { this.connectionTimeout = t; }
        public String getTablePrefix() { return tablePrefix; } public void setTablePrefix(String p) { this.tablePrefix = p; }
    }
    public static class TimingConfig {
        private int heartbeatInterval = 30;
        private int reconcileInterval = 10;
        private int scheduleInterval = 5;
        private int monitorInterval = 30;
        private int leaderCheckInterval = 5;
        private int leaderElectionInterval = 15;
        public int getHeartbeatInterval() { return heartbeatInterval; } public void setHeartbeatInterval(int i) { this.heartbeatInterval = i; }
        public int getReconcileInterval() { return reconcileInterval; } public void setReconcileInterval(int i) { this.reconcileInterval = i; }
        public int getScheduleInterval() { return scheduleInterval; } public void setScheduleInterval(int i) { this.scheduleInterval = i; }
        public int getMonitorInterval() { return monitorInterval; } public void setMonitorInterval(int i) { this.monitorInterval = i; }
        public int getLeaderCheckInterval() { return leaderCheckInterval; } public void setLeaderCheckInterval(int i) { this.leaderCheckInterval = i; }
        public int getLeaderElectionInterval() { return leaderElectionInterval; } public void setLeaderElectionInterval(int i) { this.leaderElectionInterval = i; }
    }
    public static class ResourceDefaults {
        private PodDefaults pod = new PodDefaults();
        private ServiceDefaults service = new ServiceDefaults();
        private NamespaceDefaults namespace = new NamespaceDefaults();
        public PodDefaults getPod() { return pod; } public void setPod(PodDefaults p) { this.pod = p; }
        public ServiceDefaults getService() { return service; } public void setService(ServiceDefaults s) { this.service = s; }
        public NamespaceDefaults getNamespace() { return namespace; } public void setNamespace(NamespaceDefaults n) { this.namespace = n; }
        public static class PodDefaults {
            private String imagePullPolicy = "IfNotPresent";
            private String restartPolicy = "Always";
            private int terminationGracePeriodSeconds = 30;
            public String getImagePullPolicy() { return imagePullPolicy; } public void setImagePullPolicy(String p) { this.imagePullPolicy = p; }
            public String getRestartPolicy() { return restartPolicy; } public void setRestartPolicy(String p) { this.restartPolicy = p; }
            public int getTerminationGracePeriodSeconds() { return terminationGracePeriodSeconds; } public void setTerminationGracePeriodSeconds(int s) { this.terminationGracePeriodSeconds = s; }
        }
        public static class ServiceDefaults {
            private String clusterIPRange = "10.96.0.0/12";
            public String getClusterIPRange() { return clusterIPRange; } public void setClusterIPRange(String r) { this.clusterIPRange = r; }
        }
        public static class NamespaceDefaults {
            private String defaultNs = "default";
            public String getDefaultNs() { return defaultNs; } public void setDefaultNs(String n) { this.defaultNs = n; }
        }
    }
    public static class LoggingConfig {
        private String level = "INFO";
        private boolean console = true;
        private String file;
        private String format = "[%1$tF %1$tT] [%2$s] %4$s: %5$s%n";
        public String getLevel() { return level; } public void setLevel(String l) { this.level = l; }
        public boolean isConsole() { return console; } public void setConsole(boolean c) { this.console = c; }
        public String getFile() { return file; } public void setFile(String f) { this.file = f; }
        public String getFormat() { return format; } public void setFormat(String f) { this.format = f; }
    }

    // --- accessors ---
    private StorageConfig storage = new StorageConfig();
    private TimingConfig timing = new TimingConfig();
    private ResourceDefaults defaults = new ResourceDefaults();
    private LoggingConfig logging = new LoggingConfig();

    public ClusterInfo getCluster() { return cluster; }
    public void setCluster(ClusterInfo c) { this.cluster = c; }
    public List<NodeConfig> getNodes() { return nodes; }
    public void setNodes(List<NodeConfig> n) { this.nodes = n; }
    public ControlPlane getControlPlane() { return controlPlane; }
    public void setControlPlane(ControlPlane c) { this.controlPlane = c; }
    public Network getNetwork() { return network; }
    public void setNetwork(Network n) { this.network = n; }
    public StorageConfig getStorage() { return storage; }
    public void setStorage(StorageConfig s) { this.storage = s; }
    public TimingConfig getTiming() { return timing; }
    public void setTiming(TimingConfig t) { this.timing = t; }
    public ResourceDefaults getDefaults() { return defaults; }
    public void setDefaults(ResourceDefaults d) { this.defaults = d; }
    public LoggingConfig getLogging() { return logging; }
    public void setLogging(LoggingConfig l) { this.logging = l; }

    // --- helpers ---
    public List<NodeConfig> getControlPlaneNodes() {
        List<NodeConfig> result = new ArrayList<>();
        for (NodeConfig n : nodes) {
            if ("control-plane".equals(n.getRole())) result.add(n);
        }
        return result;
    }

    public List<NodeConfig> getWorkerNodes() {
        List<NodeConfig> result = new ArrayList<>();
        for (NodeConfig n : nodes) {
            if ("worker".equals(n.getRole())) result.add(n);
        }
        return result;
    }

    // --- factory ---
    private static final ObjectMapper YAML_MAPPER = new ObjectMapper(new YAMLFactory());

    public static ClusterConfig load(String path) throws IOException {
        return YAML_MAPPER.readValue(new File(path), ClusterConfig.class);
    }

    public static ClusterConfig defaults() {
        ClusterConfig cfg = new ClusterConfig();
        ClusterInfo info = new ClusterInfo();
        info.setName("mock-cluster");
        info.setVersion("v1.28.0");
        cfg.setCluster(info);

        cfg.getNodes().add(node("master-01", "192.168.1.10", "control-plane"));
        cfg.getNodes().add(node("worker-01", "192.168.1.20", "worker"));
        cfg.getNodes().add(node("worker-02", "192.168.1.21", "worker"));

        ControlPlane cp = new ControlPlane();
        ComponentConfig api = new ComponentConfig(); api.setReplicas(1); api.setPort(6443); api.setHaMode("active-standby");
        ComponentConfig cm = new ComponentConfig(); cm.setReplicas(1); cm.setHaMode("leader-election");
        ComponentConfig sch = new ComponentConfig(); sch.setReplicas(1); sch.setHaMode("leader-election");
        EtcdConfig etcd = new EtcdConfig(); etcd.setReplicas(1); etcd.setPorts(new EtcdPorts()); etcd.setHaMode("active-standby");
        cp.setApiServer(api);
        cp.setControllerManager(cm);
        cp.setScheduler(sch);
        cp.setEtcd(etcd);
        cfg.setControlPlane(cp);

        Network net = new Network();
        net.setPodCIDR("10.244.0.0/16");
        net.setServiceCIDR("10.96.0.0/12");
        net.setClusterDNS("10.96.0.10");
        cfg.setNetwork(net);

        return cfg;
    }

    private static NodeConfig node(String name, String ip, String role) {
        NodeConfig n = new NodeConfig();
        n.setName(name);
        n.setIp(ip);
        n.setRole(role);
        return n;
    }

    // ===== 多集群配置支持 =====

    /** 多集群配置包装器 */
    public static class MultiClusterWrapper {
        private List<ClusterConfig> clusters;
        public List<ClusterConfig> getClusters() { return clusters; }
        public void setClusters(List<ClusterConfig> c) { this.clusters = c; }
    }

    /** 尝试加载多集群配置格式 (clusters: [...] ) */
    public static MultiClusterWrapper loadMulti(String path) throws IOException {
        return YAML_MAPPER.readValue(new File(path), MultiClusterWrapper.class);
    }
}

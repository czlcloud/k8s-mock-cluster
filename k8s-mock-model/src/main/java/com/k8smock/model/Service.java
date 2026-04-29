package com.k8smock.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Service implements K8sResource {
    private String kind = "Service";
    private String apiVersion = "v1";
    private ObjectMeta metadata = new ObjectMeta();
    private ServiceSpec spec = new ServiceSpec();
    private ServiceStatus status = new ServiceStatus();

    public Service() {}

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ServiceSpec {
        private String type = "ClusterIP";
        private List<ServicePort> ports = new ArrayList<>();
        private Map<String, String> selector;
        private String clusterIP;

        public String getType() { return type; }
        public void setType(String t) { this.type = t; }
        public List<ServicePort> getPorts() { return ports; }
        public void setPorts(List<ServicePort> p) { this.ports = p; }
        public Map<String, String> getSelector() { return selector; }
        public void setSelector(Map<String, String> s) { this.selector = s; }
        public String getClusterIP() { return clusterIP; }
        public void setClusterIP(String ip) { this.clusterIP = ip; }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ServicePort {
        private String name;
        private int port;
        private int targetPort;
        private int nodePort;
        private String protocol = "TCP";

        public String getName() { return name; }
        public void setName(String n) { this.name = n; }
        public int getPort() { return port; }
        public void setPort(int p) { this.port = p; }
        public int getTargetPort() { return targetPort; }
        public void setTargetPort(int p) { this.targetPort = p; }
        public int getNodePort() { return nodePort; }
        public void setNodePort(int p) { this.nodePort = p; }
        public String getProtocol() { return protocol; }
        public void setProtocol(String p) { this.protocol = p; }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ServiceStatus {
    }

    public String getKind() { return kind; }
    public void setKind(String k) { this.kind = k; }
    public String getApiVersion() { return apiVersion; }
    public void setApiVersion(String v) { this.apiVersion = v; }
    public ObjectMeta getMetadata() { return metadata; }
    public void setMetadata(ObjectMeta m) { this.metadata = m; }
    public ServiceSpec getSpec() { return spec; }
    public void setSpec(ServiceSpec s) { this.spec = s; }
    public ServiceStatus getStatus() { return status; }
    public void setStatus(ServiceStatus s) { this.status = s; }
}

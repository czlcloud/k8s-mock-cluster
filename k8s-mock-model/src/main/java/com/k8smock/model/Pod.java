package com.k8smock.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.Map;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class Pod implements K8sResource {
    private String kind = "Pod";
    private String apiVersion = "v1";
    private ObjectMeta metadata = new ObjectMeta();
    private PodSpec spec = new PodSpec();
    private PodStatus status = new PodStatus();

    public Pod() {}

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Container {
        private String name;
        private String image;
        private List<String> command;
        private List<String> args;
        private List<ContainerPort> ports;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getImage() { return image; }
        public void setImage(String image) { this.image = image; }
        public List<String> getCommand() { return command; }
        public void setCommand(List<String> c) { this.command = c; }
        public List<String> getArgs() { return args; }
        public void setArgs(List<String> a) { this.args = a; }
        public List<ContainerPort> getPorts() { return ports; }
        public void setPorts(List<ContainerPort> p) { this.ports = p; }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ContainerPort {
        private String name;
        private int containerPort;
        private String protocol = "TCP";

        public String getName() { return name; }
        public void setName(String n) { this.name = n; }
        public int getContainerPort() { return containerPort; }
        public void setContainerPort(int p) { this.containerPort = p; }
        public String getProtocol() { return protocol; }
        public void setProtocol(String p) { this.protocol = p; }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class PodSpec {
        private String restartPolicy;
        private String schedulerName;
        private List<Map<String,Object>> schedulingGates; 
        private List<Map<String,Object>> tolerations; 
        public String getRestartPolicy(){return restartPolicy;} public void setRestartPolicy(String r){this.restartPolicy=r;} 
        public String getSchedulerName(){return schedulerName;} public void setSchedulerName(String s){this.schedulerName=s;} 
        public List<Map<String,Object>> getSchedulingGates(){return schedulingGates;} public void setSchedulingGates(List<Map<String,Object>> g){this.schedulingGates=g;} 
        public List<Map<String,Object>> getTolerations(){return tolerations;} public void setTolerations(List<Map<String,Object>> t){this.tolerations=t;}
        private String nodeName;
        private List<Container> containers = new ArrayList<>();

        public String getNodeName() { return nodeName; }
        public void setNodeName(String n) { this.nodeName = n; }
        public List<Container> getContainers() { return containers; }
        public void setContainers(List<Container> c) { this.containers = c; }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class PodStatus {
        private String phase = "Pending";
        private String podIP;
        private String hostIP;
        private Instant startTime;

        public String getPhase() { return phase; }
        public void setPhase(String p) { this.phase = p; }
        public String getPodIP() { return podIP; }
        public void setPodIP(String ip) { this.podIP = ip; }
        public String getHostIP() { return hostIP; }
        public void setHostIP(String ip) { this.hostIP = ip; }
        public Instant getStartTime() { return startTime; }
        public void setStartTime(Instant t) { this.startTime = t; }
    }

    // accessors
    public String getKind() { return kind; }
    public void setKind(String k) { this.kind = k; }
    public String getApiVersion() { return apiVersion; }
    public void setApiVersion(String v) { this.apiVersion = v; }
    public ObjectMeta getMetadata() { return metadata; }
    public void setMetadata(ObjectMeta m) { this.metadata = m; }
    public PodSpec getSpec() { return spec; }
    public void setSpec(PodSpec s) { this.spec = s; }
    public PodStatus getStatus() { return status; }
    public void setStatus(PodStatus s) { this.status = s; }
}

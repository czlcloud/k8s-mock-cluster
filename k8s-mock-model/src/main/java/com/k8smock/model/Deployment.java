package com.k8smock.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.Map;

public class Deployment implements K8sResource {
    private String kind = "Deployment";
    private String apiVersion = "apps/v1";
    private ObjectMeta metadata = new ObjectMeta();
    private DeploymentSpec spec = new DeploymentSpec();
    private DeploymentStatus status = new DeploymentStatus();

    public Deployment() {}

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class DeploymentSpec {
        private int replicas = 1;
        private Map<String, String> selector;
        private PodTemplateSpec template;

        public int getReplicas() { return replicas; }
        public void setReplicas(int r) { this.replicas = r; }
        public Map<String, String> getSelector() { return selector; }
        public void setSelector(Map<String, String> s) { this.selector = s; }
        public PodTemplateSpec getTemplate() { return template; }
        public void setTemplate(PodTemplateSpec t) { this.template = t; }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class PodTemplateSpec {
        private ObjectMeta metadata = new ObjectMeta();
        private Pod.PodSpec spec = new Pod.PodSpec();

        public ObjectMeta getMetadata() { return metadata; }
        public void setMetadata(ObjectMeta m) { this.metadata = m; }
        public Pod.PodSpec getSpec() { return spec; }
        public void setSpec(Pod.PodSpec s) { this.spec = s; }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class DeploymentStatus {
        private int replicas;
        private int readyReplicas;
        private int availableReplicas;
        private int unavailableReplicas;

        public int getReplicas() { return replicas; }
        public void setReplicas(int r) { this.replicas = r; }
        public int getReadyReplicas() { return readyReplicas; }
        public void setReadyReplicas(int r) { this.readyReplicas = r; }
        public int getAvailableReplicas() { return availableReplicas; }
        public void setAvailableReplicas(int r) { this.availableReplicas = r; }
        public int getUnavailableReplicas() { return unavailableReplicas; }
        public void setUnavailableReplicas(int r) { this.unavailableReplicas = r; }
    }

    public String getKind() { return kind; }
    public void setKind(String k) { this.kind = k; }
    public String getApiVersion() { return apiVersion; }
    public void setApiVersion(String v) { this.apiVersion = v; }
    public ObjectMeta getMetadata() { return metadata; }
    public void setMetadata(ObjectMeta m) { this.metadata = m; }
    public DeploymentSpec getSpec() { return spec; }
    public void setSpec(DeploymentSpec s) { this.spec = s; }
    public DeploymentStatus getStatus() { return status; }
    public void setStatus(DeploymentStatus s) { this.status = s; }
}

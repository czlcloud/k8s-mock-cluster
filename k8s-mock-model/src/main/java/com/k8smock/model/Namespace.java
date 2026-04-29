package com.k8smock.model;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

public class Namespace implements K8sResource {
    private String kind = "Namespace"; private String apiVersion = "v1";
    private ObjectMeta metadata = new ObjectMeta();
    @JsonIgnoreProperties(ignoreUnknown = true)
    private NamespaceSpec spec = new NamespaceSpec();
    private NamespaceStatus status = new NamespaceStatus();

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class NamespaceSpec {}
    
    public static class NamespaceStatus { private String phase = "Active"; public String getPhase(){return phase;} public void setPhase(String p){this.phase=p;} }

    public String getKind() { return kind; } public void setKind(String k) { this.kind = k; }
    public String getApiVersion() { return apiVersion; } public void setApiVersion(String v) { this.apiVersion = v; }
    public ObjectMeta getMetadata() { return metadata; } public void setMetadata(ObjectMeta m) { this.metadata = m; }
    public NamespaceSpec getSpec() { return spec; } public void setSpec(NamespaceSpec s) { this.spec = s; }
    public NamespaceStatus getStatus() { return status; } public void setStatus(NamespaceStatus s) { this.status = s; }
}

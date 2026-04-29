package com.k8smock.model;

public class Secret implements K8sResource {
    private String kind = "Secret";
    private String apiVersion = "v1";
    private ObjectMeta metadata = new ObjectMeta();
    private String type = "Opaque";
    private java.util.Map<String, String> data = new java.util.LinkedHashMap<>();
    private java.util.Map<String, String> stringData;

    public String getKind() { return kind; } public void setKind(String k) { this.kind = k; }
    public String getApiVersion() { return apiVersion; } public void setApiVersion(String v) { this.apiVersion = v; }
    public ObjectMeta getMetadata() { return metadata; } public void setMetadata(ObjectMeta m) { this.metadata = m; }
    public String getType() { return type; } public void setType(String t) { this.type = t; }
    public java.util.Map<String, String> getData() { return data; } public void setData(java.util.Map<String, String> d) { this.data = d; }
    public java.util.Map<String, String> getStringData() { return stringData; } public void setStringData(java.util.Map<String, String> d) { this.stringData = d; }
}

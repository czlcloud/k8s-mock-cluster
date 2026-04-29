package com.k8smock.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

public class ConfigMap implements K8sResource {
    private String kind = "ConfigMap";
    private String apiVersion = "v1";
    private ObjectMeta metadata = new ObjectMeta();
    private Map<String, String> data = new LinkedHashMap<>();
    private Map<String, String> binaryData;

    public String getKind() { return kind; } public void setKind(String k) { this.kind = k; }
    public String getApiVersion() { return apiVersion; } public void setApiVersion(String v) { this.apiVersion = v; }
    public ObjectMeta getMetadata() { return metadata; } public void setMetadata(ObjectMeta m) { this.metadata = m; }
    public Map<String, String> getData() { return data; } public void setData(Map<String, String> d) { this.data = d; }
    public Map<String, String> getBinaryData() { return binaryData; } public void setBinaryData(Map<String, String> b) { this.binaryData = b; }
}

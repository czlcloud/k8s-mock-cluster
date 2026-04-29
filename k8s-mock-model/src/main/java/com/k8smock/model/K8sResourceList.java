package com.k8smock.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.ArrayList;
import java.util.List;

/**
 * 泛型资源列表包装器，用于API响应
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class K8sResourceList<T> {
    private String kind;
    private String apiVersion;
    private List<T> items = new ArrayList<>();

    public K8sResourceList() {}
    public K8sResourceList(String kind, String apiVersion, List<T> items) {
        this.kind = kind; this.apiVersion = apiVersion; this.items = items;
    }

    public String getKind() { return kind; }
    public void setKind(String k) { this.kind = k; }
    public String getApiVersion() { return apiVersion; }
    public void setApiVersion(String v) { this.apiVersion = v; }
    public List<T> getItems() { return items; }
    public void setItems(List<T> items) { this.items = items; }
}

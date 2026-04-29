package com.k8smock.model;

/**
 * K8s资源统一接口
 */
public interface K8sResource {
    String getKind();
    String getApiVersion();
    ObjectMeta getMetadata();
}

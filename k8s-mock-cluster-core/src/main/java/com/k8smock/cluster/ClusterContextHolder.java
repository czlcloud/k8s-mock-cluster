package com.k8smock.cluster;

/**
 * ThreadLocal持有当前请求对应的集群名称
 */
public class ClusterContextHolder {
    private static final ThreadLocal<String> CONTEXT = new ThreadLocal<>();

    public static void setClusterName(String name) { CONTEXT.set(name); }
    public static String getClusterName() { return CONTEXT.get(); }
    public static void clear() { CONTEXT.remove(); }
}

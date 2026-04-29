package com.k8smock.config;

import java.util.*;

/**
 * K8s语义版本解析 + API特性矩阵
 * 用于驱动版本感知的资源注册和API发现
 */
public class K8sVersion implements Comparable<K8sVersion> {

    private final int major;
    private final int minor;
    private final String fullVersion;

    public K8sVersion(String version) {
        this.fullVersion = version != null ? version : "v1.28.0";
        // parse "v1.28.0" or "1.28" or "v1.28.5-mock"
        String v = this.fullVersion.replaceFirst("^v", "");
        String[] parts = v.split("[.-]");
        this.major = parts.length > 0 ? parseInt(parts[0], 1) : 1;
        this.minor = parts.length > 1 ? parseInt(parts[1], 28) : 28;
    }

    public int getMajor() { return major; }
    public int getMinor() { return minor; }
    public String getFullVersion() { return fullVersion; }

    private int parseInt(String s, int def) {
        try { return Integer.parseInt(s); } catch (NumberFormatException e) { return def; }
    }

    // ===== API Group版本判断 =====

    /** 返回指定API group在此版本下所有可用的版本号列表 */
    public List<String> getAPIVersions(String group) {
        List<String> versions = new ArrayList<>();
        switch (group) {
            case "": // core
                versions.add("v1");
                break;
            case "apps":
                versions.add("v1");
                break;
            case "batch":
                versions.add("v1");
                break;
            case "networking.k8s.io":
                versions.add("v1");
                if (gTE(1, 29)) versions.add("v1alpha1"); // ServiceCIDR, IPAddress
                break;
            case "storage.k8s.io":
                versions.add("v1");
                if (gTE(1, 29)) versions.add("v1alpha1"); // VolumeAttributesClass
                break;
            case "rbac.authorization.k8s.io":
                versions.add("v1");
                break;
            case "autoscaling":
                versions.add("v1");
                versions.add("v2"); // HPA v2 since 1.23
                break;
            case "flowcontrol.apiserver.k8s.io":
                versions.add("v1"); // stable since 1.29
                if (!gTE(1, 32)) versions.add("v1beta3");
                if (!gTE(1, 29)) versions.add("v1beta2");
                break;
            case "discovery.k8s.io":
                versions.add("v1");
                break;
            case "policy":
                versions.add("v1");
                break;
            case "node.k8s.io":
                versions.add("v1");
                break;
            case "events.k8s.io":
                versions.add("v1");
                break;
            case "coordination.k8s.io":
                versions.add("v1");
                break;
            case "scheduling.k8s.io":
                versions.add("v1");
                break;
            case "apiextensions.k8s.io":
                versions.add("v1");
                break;
            case "admissionregistration.k8s.io":
                versions.add("v1");
                break;
        }
        return versions;
    }

    /** 返回所有API groups及其版本 */
    public Map<String, List<String>> getAllAPIGroups() {
        Map<String, List<String>> groups = new LinkedHashMap<>();
        String[] all = {"", "apps", "batch", "networking.k8s.io", "storage.k8s.io",
                "rbac.authorization.k8s.io", "autoscaling", "flowcontrol.apiserver.k8s.io",
                "discovery.k8s.io", "policy", "node.k8s.io", "events.k8s.io",
                "coordination.k8s.io", "scheduling.k8s.io", "apiextensions.k8s.io",
                "admissionregistration.k8s.io"};
        for (String g : all) {
            List<String> vs = getAPIVersions(g);
            if (!vs.isEmpty()) groups.put(g, vs);
        }
        return groups;
    }

    // ===== 资源可用性 =====

    /** v1.29+ 新增资源 */
    public boolean supportsV129Resources() { return gTE(1, 29); }

    // ===== 版本比较 =====
    public boolean gTE(int m, int n) {
        if (major != m) return major > m;
        return minor >= n;
    }

    @Override
    public int compareTo(K8sVersion o) {
        if (major != o.major) return Integer.compare(major, o.major);
        return Integer.compare(minor, o.minor);
    }

    @Override
    public String toString() {
        return "v" + major + "." + minor;
    }
}

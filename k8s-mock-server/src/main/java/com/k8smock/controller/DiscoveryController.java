package com.k8smock.controller;

import com.k8smock.cluster.ClusterContextHolder;
import com.k8smock.cluster.ClusterRegistry;
import com.k8smock.config.ClusterConfig;
import com.k8smock.config.K8sVersion;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

/**
 * K8s API Discovery端点 — kubectl兼容, 多集群版本自适应
 */
@RestController
public class DiscoveryController {

    private final ClusterRegistry registry;

    public DiscoveryController(ClusterRegistry registry) {
        this.registry = registry;
    }

    private K8sVersion getVersion() {
        ClusterConfig cfg = registry.getConfig(ClusterContextHolder.getClusterName());
        if (cfg != null && cfg.getCluster() != null) {
            return new K8sVersion(cfg.getCluster().getVersion());
        }
        return new K8sVersion("v1.28.0");
    }

    @GetMapping("/api")
    public Map<String, Object> coreAPI() {
        K8sVersion kv = getVersion();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("kind", "APIVersions");
        result.put("versions", Collections.singletonList("v1"));
        result.put("serverAddressByClientCIDRs", Collections.emptyList());
        return result;
    }

    @GetMapping("/apis")
    public Map<String, Object> apiGroups() {
        K8sVersion kv = getVersion();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("kind", "APIGroupList");
        result.put("apiVersion", "v1");

        List<Map<String, Object>> groups = new ArrayList<>();

        for (Map.Entry<String, List<String>> entry : kv.getAllAPIGroups().entrySet()) {
            String groupName = entry.getKey();
            List<String> versions = entry.getValue();
            if (groupName.isEmpty()) continue; // core is at /api, not /apis

            Map<String, Object> group = new LinkedHashMap<>();
            group.put("name", groupName);
            group.put("preferredVersion", newGroupVersion(versions.get(versions.size() - 1), groupName));
            group.put("versions", buildVersions(versions, groupName));
            groups.add(group);
        }

        result.put("groups", groups);
        return result;
    }

    private Map<String, String> newGroupVersion(String version, String group) {
        Map<String, String> gv = new LinkedHashMap<>();
        gv.put("groupVersion", group.isEmpty() ? version : group + "/" + version);
        gv.put("version", version);
        return gv;
    }

    private List<Map<String, String>> buildVersions(List<String> versions, String group) {
        List<Map<String, String>> result = new ArrayList<>();
        for (String v : versions) {
            Map<String, String> m = new LinkedHashMap<>();
            m.put("groupVersion", group.isEmpty() ? v : group + "/" + v);
            m.put("version", v);
            result.add(m);
        }
        return result;
    }
}

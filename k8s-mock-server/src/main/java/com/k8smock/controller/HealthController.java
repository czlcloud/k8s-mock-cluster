package com.k8smock.controller;

import com.k8smock.cluster.ClusterContextHolder;
import com.k8smock.cluster.ClusterRegistry;
import com.k8smock.config.ClusterConfig;
import com.k8smock.config.K8sVersion;
import com.k8smock.store.ResourceStore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class HealthController {

    private final ResourceStore store;
    private final ClusterRegistry registry;

    public HealthController(ResourceStore store, ClusterRegistry registry) {
        this.store = store;
        this.registry = registry;
    }

    @GetMapping({"/healthz", "/livez", "/readyz"})
    public Map<String, String> health() {
        Map<String, String> m = new HashMap<>();
        m.put("status", "ok");
        return m;
    }

    @GetMapping("/version")
    public Map<String, Object> version() {
        Map<String, Object> v = new HashMap<>();
        ClusterConfig cfg = registry.getConfig(ClusterContextHolder.getClusterName());
        if (cfg != null && cfg.getCluster() != null) {
            K8sVersion kv = new K8sVersion(cfg.getCluster().getVersion());
            v.put("major", String.valueOf(kv.getMajor()));
            v.put("minor", String.valueOf(kv.getMinor()));
            v.put("gitVersion", cfg.getCluster().getVersion() + "-mock");
        } else {
            v.put("major", "1"); v.put("minor", "28"); v.put("gitVersion", "v1.28.0-mock");
        }
        v.put("platform", "mock-java-springboot");
        return v;
    }

    @GetMapping("/api/v1")
    public Map<String, Object> clusterInfo() {
        Map<String, Object> info = new HashMap<>();
        if (store != null) {
            info.put("nodes", store.listAll("nodes").size());
            info.put("pods", store.listAll("pods").size());
            info.put("storeKeys", store.count());
        }
        return info;
    }
}

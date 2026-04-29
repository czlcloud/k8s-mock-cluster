package com.k8smock.controller;

import com.k8smock.cluster.ClusterInstance;
import com.k8smock.cluster.ClusterRegistry;
import com.k8smock.config.ClusterConfig;
import com.k8smock.store.ResourceStore;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@RestController
@RequestMapping("/api")
public class ClusterManagementController {

    private final ClusterRegistry registry;

    public ClusterManagementController(ClusterRegistry registry) {
        this.registry = registry;
    }

    @GetMapping("/clusters")
    public List<Map<String, Object>> listClusters() {
        List<Map<String, Object>> result = new ArrayList<>();
        for (ClusterInstance ci : registry.listAll()) {
            Map<String, Object> info = new LinkedHashMap<>();
            ClusterConfig cfg = ci.getConfig();
            info.put("name", ci.getName());
            info.put("version", cfg.getCluster().getVersion());
            info.put("started", ci.isStarted());
            info.put("nodes", cfg.getNodes().size());
            info.put("storeKeys", ci.getStore().count());
            result.add(info);
        }
        return result;
    }

    @GetMapping("/clusters/{name}")
    public Map<String, Object> getCluster(@PathVariable String name) {
        ClusterInstance ci = registry.get(name);
        if (ci == null) throw new RuntimeException("Cluster not found: " + name);
        Map<String, Object> info = new LinkedHashMap<>();
        ClusterConfig cfg = ci.getConfig();
        info.put("name", ci.getName());
        info.put("version", cfg.getCluster().getVersion());
        info.put("started", ci.isStarted());
        info.put("nodes", cfg.getNodes().size());
        info.put("storeKeys", ci.getStore().count());
        return info;
    }

    @PostMapping("/clusters")
    public Map<String, Object> createCluster(@RequestBody ClusterConfig config) {
        if (config.getCluster() == null || config.getCluster().getName() == null || config.getCluster().getName().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "cluster.name is required");
        }
        if (config.getNodes() == null) config.setNodes(new java.util.ArrayList<>());
        if (config.getControlPlane() == null) {
            ClusterConfig.ControlPlane cp = new ClusterConfig.ControlPlane();
            cp.setApiServer(new ClusterConfig.ComponentConfig()); cp.getApiServer().setReplicas(1); cp.getApiServer().setHaMode("active-standby");
            cp.setControllerManager(new ClusterConfig.ComponentConfig()); cp.getControllerManager().setReplicas(1); cp.getControllerManager().setHaMode("leader-election");
            cp.setScheduler(new ClusterConfig.ComponentConfig()); cp.getScheduler().setReplicas(1); cp.getScheduler().setHaMode("leader-election");
            cp.setEtcd(new ClusterConfig.EtcdConfig()); cp.getEtcd().setReplicas(1); cp.getEtcd().setHaMode("active-standby");
            config.setControlPlane(cp);
        }
        if (config.getStorage() == null) {
            ClusterConfig.StorageConfig sc = new ClusterConfig.StorageConfig();
            sc.setBackend("memory"); config.setStorage(sc);
        }
        String name = config.getCluster().getName();
        try {
            registry.register(name, config);
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("status", "created");
        result.put("name", name);
        return result;
    }

    @DeleteMapping("/clusters/{name}")
    public Map<String, Object> deleteCluster(@PathVariable String name) {
        if (registry.get(name) == null) throw new RuntimeException("Cluster not found: " + name);
        registry.unregister(name);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("status", "deleted");
        result.put("name", name);
        return result;
    }

    /** 获取指定集群的资源统计 */
    @GetMapping("/clusters/{name}/stats")
    public Map<String, Object> clusterStats(@PathVariable String name) {
        ClusterInstance ci = registry.get(name);
        if (ci == null) throw new RuntimeException("Cluster not found: " + name);
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("name", name);
        stats.put("version", ci.getConfig().getCluster().getVersion());
        stats.put("started", ci.isStarted());
        stats.put("nodes", ci.getStore().listAll("nodes").size());
        stats.put("pods", ci.getStore().listAll("pods").size());
        stats.put("deployments", ci.getStore().listAll("deployments").size());
        stats.put("services", ci.getStore().listAll("services").size());
        stats.put("configmaps", ci.getStore().listAll("configmaps").size());
        stats.put("secrets", ci.getStore().listAll("secrets").size());
        stats.put("jobs", ci.getStore().listAll("jobs").size());
        stats.put("total", ci.getStore().count());
        return stats;
    }
}

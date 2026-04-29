package com.k8smock.cluster;

import com.k8smock.config.ClusterConfig;
import com.k8smock.ha.HAManager;
import com.k8smock.store.ResourceStore;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

/**
 * 集群注册表 — 管理所有 ClusterInstance
 */
public class ClusterRegistry {
    private static final Logger LOG = Logger.getLogger(ClusterRegistry.class.getName());

    private final ConcurrentHashMap<String, ClusterInstance> clusters = new ConcurrentHashMap<>();
    private volatile String defaultName;

    /** 注册并启动一个集群 */
    public ClusterInstance register(String name, ClusterConfig config) throws IOException, InterruptedException {
        if (clusters.containsKey(name)) {
            throw new IllegalArgumentException("Cluster '" + name + "' already exists");
        }
        ClusterInstance instance = new ClusterInstance(name, config);
        instance.start();
        clusters.put(name, instance);
        if (defaultName == null) defaultName = name;
        LOG.info("[ClusterRegistry] Registered: " + name + " (total: " + clusters.size() + ")");
        return instance;
    }

    /** 注销一个集群 */
    public void unregister(String name) {
        ClusterInstance instance = clusters.remove(name);
        if (instance != null) {
            instance.stop();
            if (name.equals(defaultName)) {
                defaultName = clusters.keys().nextElement();
            }
            LOG.info("[ClusterRegistry] Unregistered: " + name);
        }
    }

    public ClusterInstance get(String name) {
        return name != null ? clusters.get(name) : null;
    }

    public Collection<ClusterInstance> listAll() {
        return Collections.unmodifiableCollection(clusters.values());
    }

    public Set<String> listNames() {
        return Collections.unmodifiableSet(clusters.keySet());
    }

    public String getDefaultName() { return defaultName; }
    public int count() { return clusters.size(); }

    public ResourceStore getStore(String name) {
        ClusterInstance ci = get(name);
        return ci != null ? ci.getStore() : null;
    }

    public ClusterConfig getConfig(String name) {
        ClusterInstance ci = get(name);
        return ci != null ? ci.getConfig() : null;
    }

    public HAManager getHaManager(String name) {
        ClusterInstance ci = get(name);
        return ci != null ? ci.getHaManager() : null;
    }

    public void shutdown() {
        for (ClusterInstance ci : clusters.values()) {
            ci.stop();
        }
        clusters.clear();
    }
}

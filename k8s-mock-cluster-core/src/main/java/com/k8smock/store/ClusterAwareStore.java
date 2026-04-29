package com.k8smock.store;

import com.k8smock.cluster.ClusterContextHolder;
import com.k8smock.cluster.ClusterRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.logging.Logger;

/**
 * 集群感知的ResourceStore代理 — 根据ThreadLocal中当前集群名转发到对应集群的store
 */
public class ClusterAwareStore implements ResourceStore {
    private static final Logger LOG = Logger.getLogger(ClusterAwareStore.class.getName());

    private final ClusterRegistry registry;

    public ClusterAwareStore(ClusterRegistry registry) {
        this.registry = registry;
    }

    private ResourceStore currentStore() {
        String name = ClusterContextHolder.getClusterName();
        ResourceStore store = registry.getStore(name);
        if (store == null) {
            throw new RuntimeException("No cluster found: " + name);
        }
        return store;
    }

    @Override public void create(String kind, String namespace, String name, Object obj) {
        currentStore().create(kind, namespace, name, obj);
    }

    @Override public Object get(String kind, String namespace, String name) {
        return currentStore().get(kind, namespace, name);
    }

    @Override public void update(String kind, String namespace, String name, Object obj) {
        currentStore().update(kind, namespace, name, obj);
    }

    @Override public void delete(String kind, String namespace, String name) {
        currentStore().delete(kind, namespace, name);
    }

    @Override public List<Object> list(String kind, String namespace) {
        return currentStore().list(kind, namespace);
    }

    @Override public List<Object> listAll(String kind) {
        return currentStore().listAll(kind);
    }

    @Override public boolean exists(String kind, String namespace, String name) {
        return currentStore().exists(kind, namespace, name);
    }

    @Override public int count() {
        return currentStore().count();
    }

    @Override public long version() {
        return currentStore().version();
    }

    @Override public String watch(String kind, String namespace, Consumer<WatchEvent> callback) {
        return currentStore().watch(kind, namespace, callback);
    }

    @Override public void unwatch(String watchId) {
        // 遍历所有集群unwatch
        for (com.k8smock.cluster.ClusterInstance ci : registry.listAll()) {
            ci.getStore().unwatch(watchId);
        }
    }

    @Override public void init(Map<String, Object> config) {
        // 由 ClusterInstance 内部创建store时调用, proxy本身不需要init
    }

    @Override public void close() {
        registry.shutdown();
    }
}

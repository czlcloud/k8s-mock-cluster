package com.k8smock.store;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;

/**
 * 模拟etcd的in-memory key-value存储
 */
public class EtcdStore implements ResourceStore {
    private final ConcurrentHashMap<String, Object> data = new ConcurrentHashMap<>();
    private final AtomicLong version = new AtomicLong(0);
    private final ConcurrentHashMap<String, List<Consumer<WatchEvent>>> watchers = new ConcurrentHashMap<>();

    private String key(String kind, String namespace, String name) {
        return String.format("/registry/%s/%s/%s", kind, namespace, name);
    }

    private String prefix(String kind, String namespace) {
        return String.format("/registry/%s/%s/", kind, namespace);
    }

    @Override
    public void create(String kind, String namespace, String name, Object obj) {
        String k = key(kind, namespace, name);
        if (data.containsKey(k)) {
            throw new RuntimeException(kind + " " + namespace + "/" + name + " already exists");
        }
        data.put(k, obj);
        version.incrementAndGet();
        notify(new WatchEvent(EventType.ADDED, obj));
    }

    @Override
    public Object get(String kind, String namespace, String name) {
        String k = key(kind, namespace, name);
        Object obj = data.get(k);
        if (obj == null) {
            throw new RuntimeException(kind + " " + namespace + "/" + name + " not found");
        }
        return obj;
    }

    @Override
    public void update(String kind, String namespace, String name, Object obj) {
        String k = key(kind, namespace, name);
        if (!data.containsKey(k)) {
            throw new RuntimeException(kind + " " + namespace + "/" + name + " not found");
        }
        data.put(k, obj);
        version.incrementAndGet();
        notify(new WatchEvent(EventType.MODIFIED, obj));
    }

    @Override
    public void delete(String kind, String namespace, String name) {
        String k = key(kind, namespace, name);
        Object obj = data.get(k);
        if (obj == null) {
            throw new RuntimeException(kind + " " + namespace + "/" + name + " not found");
        }
        notify(new WatchEvent(EventType.DELETED, obj));
        data.remove(k);
        version.incrementAndGet();
    }

    @Override
    public List<Object> list(String kind, String namespace) {
        String p = prefix(kind, namespace);
        List<Object> result = new ArrayList<>();
        for (Map.Entry<String, Object> entry : data.entrySet()) {
            if (entry.getKey().startsWith(p)) result.add(entry.getValue());
        }
        return result;
    }

    @Override
    public List<Object> listAll(String kind) {
        String p = String.format("/registry/%s/", kind);
        List<Object> result = new ArrayList<>();
        for (Map.Entry<String, Object> entry : data.entrySet()) {
            if (entry.getKey().startsWith(p)) result.add(entry.getValue());
        }
        return result;
    }

    @Override
    public boolean exists(String kind, String namespace, String name) {
        return data.containsKey(key(kind, namespace, name));
    }

    @Override
    public int count() {
        return data.size();
    }

    @Override
    public long version() {
        return version.get();
    }

    @Override
    public String watch(String kind, String namespace, Consumer<WatchEvent> callback) {
        String watchId = UUID.randomUUID().toString().substring(0, 16);
        watchers.computeIfAbsent(watchId, k -> new CopyOnWriteArrayList<>()).add(callback);
        return watchId;
    }

    @Override
    public void unwatch(String watchId) {
        watchers.remove(watchId);
    }

    @Override
    public void init(Map<String, Object> config) {
        // in-memory 模式无需初始化
    }

    @Override
    public void close() {
        // in-memory 模式无需清理
    }

    private void notify(WatchEvent event) {
        for (Map.Entry<String, List<Consumer<WatchEvent>>> entry : watchers.entrySet()) {
            for (Consumer<WatchEvent> cb : entry.getValue()) {
                new Thread(new Runnable() {
                    public void run() { cb.accept(event); }
                }).start();
            }
        }
    }
}

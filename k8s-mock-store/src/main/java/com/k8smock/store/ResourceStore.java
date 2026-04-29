package com.k8smock.store;

import java.util.*;
import java.util.function.Consumer;

/**
 * 资源存储抽象接口，支持 memory / mysql 两种后端
 */
public interface ResourceStore {

    enum EventType { ADDED, MODIFIED, DELETED }

    class WatchEvent {
        private final EventType type;
        private final Object object;
        public WatchEvent(EventType type, Object object) { this.type = type; this.object = object; }
        public EventType getType() { return type; }
        public Object getObject() { return object; }
    }

    void create(String kind, String namespace, String name, Object obj);

    Object get(String kind, String namespace, String name);

    void update(String kind, String namespace, String name, Object obj);

    void delete(String kind, String namespace, String name);

    List<Object> list(String kind, String namespace);

    List<Object> listAll(String kind);

    boolean exists(String kind, String namespace, String name);

    int count();

    long version();

    String watch(String kind, String namespace, Consumer<WatchEvent> callback);

    void unwatch(String watchId);

    void init(Map<String, Object> config);

    void close();
}

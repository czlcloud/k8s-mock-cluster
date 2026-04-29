package com.k8smock.store;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.k8smock.config.CryptoUtil;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Consumer;
import java.util.logging.Logger;

/**
 * MySQL-backed ResourceStore — 共享表 + cluster_name 列区分集群
 */
public class MysqlStore implements ResourceStore {
    private static final Logger LOG = Logger.getLogger(MysqlStore.class.getName());

    private HikariDataSource dataSource;
    private final ObjectMapper json = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    private String clusterName;
    private String tablePrefix = "k8s_";
    private String resourcesTable;
    private String eventsTable;

    private final ConcurrentHashMap<String, List<Consumer<WatchEvent>>> watchers = new ConcurrentHashMap<>();
    private final ScheduledExecutorService watchPoller = Executors.newSingleThreadScheduledExecutor();
    private long lastEventId = 0;

    @Override
    @SuppressWarnings("unchecked")
    public void init(Map<String, Object> config) {
        String host = getStr(config, "host", "localhost");
        int port = getInt(config, "port", 3306);
        String database = getStr(config, "database", "k8s_mock");
        String username = getStr(config, "username", "root");
        String password = CryptoUtil.decryptIfNeeded(getStr(config, "password", ""));
        int poolSize = getInt(config, "poolSize", 10);
        int maxLifetime = getInt(config, "maxLifetime", 1800000);
        int connTimeout = getInt(config, "connectionTimeout", 30000);
        tablePrefix = getStr(config, "tablePrefix", "k8s_");
        clusterName = getStr(config, "clusterName", "default");

        resourcesTable = tablePrefix + "resources";
        eventsTable = tablePrefix + "watch_events";

        // 先创建数据库
        String initUrl = String.format("jdbc:mysql://%s:%d?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8", host, port);
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            java.sql.Connection initConn = java.sql.DriverManager.getConnection(initUrl, username, password);
            initConn.createStatement().execute("CREATE DATABASE IF NOT EXISTS `" + database + "` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
            initConn.close();
        } catch (Exception e) {
            LOG.warning("[mysql-store] Database init: " + e.getMessage());
        }

        String jdbcUrl = String.format("jdbc:mysql://%s:%d/%s?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8",
                host, port, database);
        HikariConfig hcfg = new HikariConfig();
        hcfg.setJdbcUrl(jdbcUrl);
        hcfg.setUsername(username);
        hcfg.setPassword(password);
        hcfg.setMaximumPoolSize(poolSize);
        hcfg.setMaxLifetime(maxLifetime);
        hcfg.setConnectionTimeout(connTimeout);
        hcfg.setDriverClassName("com.mysql.cj.jdbc.Driver");

        try {
            this.dataSource = new HikariDataSource(hcfg);
            ensureSchema();
            LOG.info("[mysql-store] cluster=" + clusterName + " connected to " + host + ":" + port + "/" + database);
        } catch (Exception e) {
            throw new RuntimeException("MySQL connection failed: " + e.getMessage(), e);
        }

        watchPoller.scheduleAtFixedRate(this::pollWatchEvents, 1, 1, TimeUnit.SECONDS);
    }

    private void ensureSchema() throws SQLException {
        try (Connection conn = dataSource.getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS " + resourcesTable + " (" +
                    "id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键'," +
                    "cluster_name VARCHAR(64) NOT NULL COMMENT '集群名称'," +
                    "kind VARCHAR(64) NOT NULL COMMENT '资源类型'," +
                    "namespace VARCHAR(253) NOT NULL DEFAULT '' COMMENT '命名空间'," +
                    "name VARCHAR(253) NOT NULL COMMENT '资源名称'," +
                    "data JSON NOT NULL COMMENT '资源数据'," +
                    "version BIGINT DEFAULT 1 COMMENT '版本号'," +
                    "created_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间'," +
                    "updated_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间'," +
                    "UNIQUE KEY uk_resource (cluster_name, kind, namespace, name)," +
                    "INDEX idx_cluster_kind (cluster_name, kind)," +
                    "INDEX idx_cluster_ns (cluster_name, namespace)" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='K8s资源表'");

            stmt.execute("CREATE TABLE IF NOT EXISTS " + eventsTable + " (" +
                    "id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键'," +
                    "cluster_name VARCHAR(64) NOT NULL COMMENT '集群名称'," +
                    "event_type VARCHAR(16) NOT NULL COMMENT '事件类型'," +
                    "kind VARCHAR(64) NOT NULL COMMENT '资源类型'," +
                    "namespace VARCHAR(253) NOT NULL DEFAULT '' COMMENT '命名空间'," +
                    "name VARCHAR(253) NOT NULL COMMENT '资源名称'," +
                    "data JSON NOT NULL COMMENT '事件数据'," +
                    "event_time DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3) COMMENT '事件时间'," +
                    "INDEX idx_cluster_time (cluster_name, event_time)" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='K8s Watch事件表'");

            LOG.info("[mysql-store] Schema ensured: " + resourcesTable + ", " + eventsTable);
        }
    }

    // ===== CRUD (全部带 cluster_name) =====

    @Override
    public void create(String kind, String namespace, String name, Object obj) {
        try (Connection conn = dataSource.getConnection()) {
            PreparedStatement check = conn.prepareStatement(
                    "SELECT 1 FROM " + resourcesTable + " WHERE cluster_name=? AND kind=? AND namespace=? AND name=?");
            check.setString(1, clusterName); check.setString(2, kind);
            check.setString(3, namespace); check.setString(4, name);
            if (check.executeQuery().next())
                throw new RuntimeException(kind + " " + namespace + "/" + name + " already exists");

            String data = json.writeValueAsString(obj);
            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO " + resourcesTable + " (cluster_name,kind,namespace,name,data) VALUES (?,?,?,?,?)");
            ps.setString(1, clusterName); ps.setString(2, kind);
            ps.setString(3, namespace); ps.setString(4, name); ps.setString(5, data);
            ps.executeUpdate();

            writeEvent(kind, namespace, name, "ADDED", data, conn);
        } catch (SQLException e) {
            throw new RuntimeException("MySQL create error: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @Override
    public Object get(String kind, String namespace, String name) {
        try (Connection conn = dataSource.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT data FROM " + resourcesTable + " WHERE cluster_name=? AND kind=? AND namespace=? AND name=?");
            ps.setString(1, clusterName); ps.setString(2, kind);
            ps.setString(3, namespace); ps.setString(4, name);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return json.readValue(rs.getString("data"), Object.class);
            throw new RuntimeException(kind + " " + namespace + "/" + name + " not found");
        } catch (SQLException e) {
            throw new RuntimeException("MySQL get error: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @Override
    public void update(String kind, String namespace, String name, Object obj) {
        try (Connection conn = dataSource.getConnection()) {
            String data = json.writeValueAsString(obj);
            PreparedStatement ps = conn.prepareStatement(
                    "UPDATE " + resourcesTable + " SET data=?, version=version+1 WHERE cluster_name=? AND kind=? AND namespace=? AND name=?");
            ps.setString(1, data); ps.setString(2, clusterName);
            ps.setString(3, kind); ps.setString(4, namespace); ps.setString(5, name);
            if (ps.executeUpdate() == 0)
                throw new RuntimeException(kind + " " + namespace + "/" + name + " not found");
            writeEvent(kind, namespace, name, "MODIFIED", data, conn);
        } catch (SQLException e) {
            throw new RuntimeException("MySQL update error: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @Override
    public void delete(String kind, String namespace, String name) {
        try (Connection conn = dataSource.getConnection()) {
            PreparedStatement get = conn.prepareStatement(
                    "SELECT data FROM " + resourcesTable + " WHERE cluster_name=? AND kind=? AND namespace=? AND name=?");
            get.setString(1, clusterName); get.setString(2, kind);
            get.setString(3, namespace); get.setString(4, name);
            ResultSet rs = get.executeQuery();
            if (!rs.next()) throw new RuntimeException(kind + " " + namespace + "/" + name + " not found");
            String data = rs.getString("data");

            PreparedStatement ps = conn.prepareStatement(
                    "DELETE FROM " + resourcesTable + " WHERE cluster_name=? AND kind=? AND namespace=? AND name=?");
            ps.setString(1, clusterName); ps.setString(2, kind);
            ps.setString(3, namespace); ps.setString(4, name);
            ps.executeUpdate();
            writeEvent(kind, namespace, name, "DELETED", data, conn);
        } catch (SQLException e) {
            throw new RuntimeException("MySQL delete error: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @Override
    public List<Object> list(String kind, String namespace) {
        List<Object> result = new ArrayList<>();
        try (Connection conn = dataSource.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT data FROM " + resourcesTable + " WHERE cluster_name=? AND kind=? AND namespace=?");
            ps.setString(1, clusterName); ps.setString(2, kind); ps.setString(3, namespace);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) result.add(json.readValue(rs.getString("data"), Object.class));
        } catch (Exception e) {
            LOG.warning("MySQL list error: " + e.getMessage());
        }
        return result;
    }

    @Override
    public List<Object> listAll(String kind) {
        List<Object> result = new ArrayList<>();
        try (Connection conn = dataSource.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT data FROM " + resourcesTable + " WHERE cluster_name=? AND kind=?");
            ps.setString(1, clusterName); ps.setString(2, kind);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) result.add(json.readValue(rs.getString("data"), Object.class));
        } catch (Exception e) {
            LOG.warning("MySQL listAll error: " + e.getMessage());
        }
        return result;
    }

    @Override
    public boolean exists(String kind, String namespace, String name) {
        try (Connection conn = dataSource.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT 1 FROM " + resourcesTable + " WHERE cluster_name=? AND kind=? AND namespace=? AND name=?");
            ps.setString(1, clusterName); ps.setString(2, kind);
            ps.setString(3, namespace); ps.setString(4, name);
            return ps.executeQuery().next();
        } catch (SQLException e) { return false; }
    }

    @Override
    public int count() {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM " + resourcesTable + " WHERE cluster_name=?")) {
            ps.setString(1, clusterName);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException ignored) {}
        return 0;
    }

    @Override
    public long version() {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COALESCE(MAX(version),0) FROM " + resourcesTable + " WHERE cluster_name=?")) {
            ps.setString(1, clusterName);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getLong(1);
        } catch (SQLException ignored) {}
        return 0;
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
    public void close() {
        watchPoller.shutdown();
        if (dataSource != null) dataSource.close();
        LOG.info("[mysql-store] cluster=" + clusterName + " closed");
    }

    // ===== Internal =====

    private void writeEvent(String kind, String namespace, String name, String eventType, String data, Connection conn) throws SQLException {
        PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO " + eventsTable + " (cluster_name,event_type,kind,namespace,name,data) VALUES (?,?,?,?,?,?)");
        ps.setString(1, clusterName); ps.setString(2, eventType); ps.setString(3, kind);
        ps.setString(4, namespace); ps.setString(5, name); ps.setString(6, data);
        ps.executeUpdate();
    }

    private void pollWatchEvents() {
        try (Connection conn = dataSource.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT id,event_type,kind,namespace,name,data FROM " + eventsTable + " WHERE cluster_name=? AND id > ? ORDER BY id");
            ps.setString(1, clusterName); ps.setLong(2, lastEventId);
            ResultSet rs = ps.executeQuery();
            boolean hasEvents = false;
            while (rs.next()) {
                hasEvents = true;
                long id = rs.getLong("id");
                lastEventId = Math.max(lastEventId, id);
                String eventType = rs.getString("event_type");
                String data = rs.getString("data");
                EventType type = EventType.valueOf(eventType);
                WatchEvent event = new WatchEvent(type, json.readValue(data, Object.class));
                for (Map.Entry<String, List<Consumer<WatchEvent>>> entry : watchers.entrySet()) {
                    for (Consumer<WatchEvent> cb : entry.getValue()) {
                        new Thread(new Runnable() { public void run() { cb.accept(event); } }).start();
                    }
                }
            }
            if (!hasEvents && lastEventId > 10000) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute("DELETE FROM " + eventsTable + " WHERE cluster_name='" + clusterName + "' AND id < " + (lastEventId - 5000));
                } catch (SQLException ignored) {}
            }
        } catch (Exception e) {
            LOG.fine("Watch poll: " + e.getMessage());
        }
    }

    private String getStr(Map<String, Object> config, String key, String defaultValue) {
        Object v = config.get(key);
        return v != null ? v.toString() : defaultValue;
    }

    private int getInt(Map<String, Object> config, String key, int defaultValue) {
        Object v = config.get(key);
        if (v instanceof Number) return ((Number) v).intValue();
        if (v != null) try { return Integer.parseInt(v.toString()); } catch (NumberFormatException ignored) {}
        return defaultValue;
    }
}

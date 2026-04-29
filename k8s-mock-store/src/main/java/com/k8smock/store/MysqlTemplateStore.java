package com.k8smock.store;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.k8smock.config.CryptoUtil;
import com.k8smock.model.Template;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.core.io.ClassPathResource;

import java.io.InputStream;
import java.sql.*;
import java.util.*;
import java.util.logging.Logger;

/**
 * MySQL模板存储 — 独立 k8s_resource_templates 表，集群无关
 * 内置模板从 classpath:builtin-templates.json 加载
 */
public class MysqlTemplateStore implements TemplateStore {
    private static final Logger LOG = Logger.getLogger(MysqlTemplateStore.class.getName());
    private final ObjectMapper json = new ObjectMapper();
    private HikariDataSource dataSource;

    public void init(Map<String, Object> config, ResourceStore store) {
        String host = getStr(config, "host", "localhost");
        int port = getInt(config, "port", 3306);
        String database = getStr(config, "database", "k8s_mock");
        String username = getStr(config, "username", "root");
        String password = CryptoUtil.decryptIfNeeded(getStr(config, "password", ""));
        int poolSize = getInt(config, "poolSize", 5);

        String jdbcUrl = String.format("jdbc:mysql://%s:%d/%s?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8",
                host, port, database);
        HikariConfig hcfg = new HikariConfig();
        hcfg.setJdbcUrl(jdbcUrl); hcfg.setUsername(username); hcfg.setPassword(password);
        hcfg.setMaximumPoolSize(poolSize); hcfg.setDriverClassName("com.mysql.cj.jdbc.Driver");

        try {
            this.dataSource = new HikariDataSource(hcfg);
            ensureSchema();
            if (listAll().isEmpty()) seedBuiltinTemplates();
        } catch (Exception e) {
            throw new RuntimeException("MysqlTemplateStore init failed: " + e.getMessage(), e);
        }
    }

    @Override
    public void init(ResourceStore store) { init(new HashMap<>(), store); }

    private void ensureSchema() throws SQLException {
        try (Connection conn = dataSource.getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS k8s_resource_templates (" +
                    "id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键'," +
                    "name VARCHAR(128) NOT NULL COMMENT '模板名称'," +
                    "resource_kind VARCHAR(64) NOT NULL COMMENT '目标资源类型'," +
                    "resource_api_version VARCHAR(64) NOT NULL DEFAULT 'v1' COMMENT 'API版本'," +
                    "description VARCHAR(256) COMMENT '模板描述'," +
                    "content JSON NOT NULL COMMENT 'JSON Schema内容'," +
                    "category VARCHAR(32) NOT NULL DEFAULT 'custom' COMMENT '分类'," +
                    "namespaced TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否命名空间级'," +
                    "builtin TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否内置模板'," +
                    "created_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间'," +
                    "UNIQUE KEY uk_name (name)," +
                    "INDEX idx_resource_kind (resource_kind)," +
                    "INDEX idx_category (category)" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='K8s资源Schema模板表'");
        }
    }

    // ===== CRUD =====

    @Override
    public List<Template> listAll() {
        List<Template> list = new ArrayList<>();
        try (Connection c = dataSource.getConnection(); Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT * FROM k8s_resource_templates ORDER BY category, name")) {
            while (rs.next()) list.add(rowToTemplate(rs));
        } catch (SQLException e) { LOG.warning("listAll: " + e.getMessage()); }
        return list;
    }

    @Override
    public List<Template> listByResourceKind(String kind) {
        List<Template> list = new ArrayList<>();
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM k8s_resource_templates WHERE resource_kind=? ORDER BY name")) {
            ps.setString(1, kind);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(rowToTemplate(rs));
        } catch (SQLException e) { LOG.warning("listByKind: " + e.getMessage()); }
        return list;
    }

    @Override
    public Template getByName(String name) {
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM k8s_resource_templates WHERE name=?")) {
            ps.setString(1, name);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rowToTemplate(rs);
        } catch (SQLException e) { LOG.warning("getByName: " + e.getMessage()); }
        return null;
    }

    @Override
    public Template create(Template template) {
        template.setBuiltin(false);
        try (Connection c = dataSource.getConnection()) {
            PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO k8s_resource_templates (name,resource_kind,resource_api_version,description,content,category,namespaced,builtin) VALUES (?,?,?,?,?,?,?,0)");
            ps.setString(1, template.getName()); ps.setString(2, template.getResourceKind());
            ps.setString(3, template.getResourceApiVersion()); ps.setString(4, template.getDescription());
            ps.setString(5, template.getContent()); ps.setString(6, template.getCategory());
            ps.setBoolean(7, template.isNamespaced()); ps.executeUpdate();
            return getByName(template.getName());
        } catch (SQLException e) {
            if (e.getMessage().contains("Duplicate")) throw new RuntimeException("Template exists: " + template.getName());
            throw new RuntimeException("Create failed: " + e.getMessage());
        }
    }

    @Override
    public Template update(String name, Template template) {
        Template existing = getByName(name);
        if (existing == null) throw new RuntimeException("Template not found: " + name);
        if (existing.isBuiltin()) throw new RuntimeException("Cannot modify builtin template: " + name);
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE k8s_resource_templates SET content=?,description=?,category=? WHERE name=?")) {
            ps.setString(1, template.getContent()); ps.setString(2, template.getDescription());
            ps.setString(3, template.getCategory()); ps.setString(4, name);
            ps.executeUpdate();
            return getByName(name);
        } catch (SQLException e) { throw new RuntimeException("Update failed: " + e.getMessage()); }
    }

    @Override
    public void delete(String name) {
        Template t = getByName(name);
        if (t == null) throw new RuntimeException("Template not found: " + name);
        if (t.isBuiltin()) throw new RuntimeException("Cannot delete builtin template: " + name);
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM k8s_resource_templates WHERE name=? AND builtin=0")) {
            ps.setString(1, name);
            if (ps.executeUpdate() == 0) throw new RuntimeException("Cannot delete builtin template");
        } catch (SQLException e) { throw new RuntimeException("Delete failed: " + e.getMessage()); }
    }

    // ===== Seed =====

    private void seedBuiltinTemplates() {
        LOG.info("[mysql-template] Seeding builtin templates...");
        try {
            ClassPathResource resource = new ClassPathResource("builtin-templates.json");
            InputStream is = resource.getInputStream();
            List<Map<String, Object>> list = json.readValue(is, new TypeReference<List<Map<String, Object>>>() {});
            for (Map<String, Object> m : list) {
                try (Connection c = dataSource.getConnection();
                     PreparedStatement ps = c.prepareStatement(
                             "INSERT INTO k8s_resource_templates (name,resource_kind,resource_api_version,description,content,category,namespaced,builtin) VALUES (?,?,?,?,?,?,?,1)")) {
                    ps.setString(1, (String) m.get("name")); ps.setString(2, (String) m.get("resourceKind"));
                    ps.setString(3, (String) m.get("resourceApiVersion")); ps.setString(4, (String) m.get("description"));
                    ps.setString(5, (String) m.get("content")); ps.setString(6, (String) m.get("category"));
                    ps.setBoolean(7, (Boolean) m.get("namespaced")); ps.executeUpdate();
                } catch (SQLException e) { LOG.fine("Seed " + m.get("name") + ": " + e.getMessage()); }
            }
        } catch (Exception e) {
            LOG.warning("[mysql-template] Seed failed: " + e.getMessage());
        }
        LOG.info("[mysql-template] Seeded " + listAll().size() + " templates");
    }

    // ===== Helpers =====

    private Template rowToTemplate(ResultSet rs) throws SQLException {
        Template t = new Template();
        t.setId(rs.getLong("id")); t.setName(rs.getString("name"));
        t.setResourceKind(rs.getString("resource_kind")); t.setResourceApiVersion(rs.getString("resource_api_version"));
        t.setDescription(rs.getString("description")); t.setContent(rs.getString("content"));
        t.setCategory(rs.getString("category")); t.setNamespaced(rs.getBoolean("namespaced"));
        t.setBuiltin(rs.getBoolean("builtin"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) t.setCreatedAt(ts.toString());
        return t;
    }

    private String getStr(Map<String, Object> config, String key, String def) {
        Object v = config.get(key); return v != null ? v.toString() : def;
    }
    private int getInt(Map<String, Object> config, String key, int def) {
        Object v = config.get(key);
        if (v instanceof Number) return ((Number) v).intValue();
        if (v != null) try { return Integer.parseInt(v.toString()); } catch (Exception ignored) {} return def;
    }
}

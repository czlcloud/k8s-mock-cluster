package com.k8smock.store;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

@Configuration
public class StoreAutoConfiguration {

    @Autowired
    private Environment env;

    @Bean
    @ConditionalOnMissingBean
    public TemplateStore templateStore() {
        // 统一从 Spring Environment 读取，由 ClusterAutoConfiguration 桥接 config.yaml 属性
        String backend = env.getProperty("k8s.mock.storage.backend", "memory");
        if ("mysql".equalsIgnoreCase(backend)) {
            try {
                MysqlTemplateStore store = new MysqlTemplateStore();
                java.util.Map<String, Object> config = new java.util.HashMap<>();
                config.put("host", env.getProperty("k8s.mock.storage.mysql.host", "localhost"));
                config.put("port", getInt("k8s.mock.storage.mysql.port", 3306));
                config.put("database", env.getProperty("k8s.mock.storage.mysql.database", "k8s_mock"));
                config.put("username", env.getProperty("k8s.mock.storage.mysql.username", "root"));
                config.put("password", env.getProperty("k8s.mock.storage.mysql.password", ""));
                store.init(config, null);
                return store;
            } catch (Exception e) { /* fallback to memory */ }
        }
        MemoryTemplateStore store = new MemoryTemplateStore();
        store.init(null);
        return store;
    }

    private int getInt(String key, int def) {
        String v = env.getProperty(key);
        if (v != null) try { return Integer.parseInt(v); } catch (Exception ignored) {} return def;
    }
}

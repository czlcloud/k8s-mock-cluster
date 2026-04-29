package com.k8smock.cluster;

import com.k8smock.config.ClusterConfig;
import com.k8smock.store.ClusterAwareStore;
import com.k8smock.store.ResourceStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

@Configuration
public class ClusterAutoConfiguration {
    private static final Logger LOG = Logger.getLogger(ClusterAutoConfiguration.class.getName());

    @Autowired
    private Environment env;

    @Bean
    @ConditionalOnMissingBean
    public ClusterRegistry clusterRegistry() {
        ClusterRegistry registry = new ClusterRegistry();
        List<ClusterConfig> configs = loadConfigs();

        // 将 config.yaml 中的 storage 配置桥接到 Spring Environment
        if (!configs.isEmpty()) {
            ClusterConfig.StorageConfig sc = configs.get(0).getStorage();
            if (sc != null) {
                System.setProperty("k8s.mock.storage.backend", sc.getBackend());
                if (sc.getMysql() != null) {
                    System.setProperty("k8s.mock.storage.mysql.host", sc.getMysql().getHost());
                    System.setProperty("k8s.mock.storage.mysql.port", String.valueOf(sc.getMysql().getPort()));
                    System.setProperty("k8s.mock.storage.mysql.database", sc.getMysql().getDatabase());
                    System.setProperty("k8s.mock.storage.mysql.username", sc.getMysql().getUsername());
                    System.setProperty("k8s.mock.storage.mysql.password", sc.getMysql().getPassword());
                }
            }
        }

        for (ClusterConfig cfg : configs) {
            try {
                String clusterName = cfg.getCluster().getName();
                registry.register(clusterName, cfg);
                LOG.info("[AutoConfig] Cluster '" + clusterName + "' started");
            } catch (Exception e) {
                LOG.warning("[AutoConfig] Failed to start cluster: " + e.getMessage());
            }
        }

        if (registry.count() == 0) {
            LOG.warning("[AutoConfig] No clusters configured, starting default");
            try { registry.register("default", ClusterConfig.defaults()); } catch (Exception e) {}
        }

        return registry;
    }

    @Bean
    @ConditionalOnMissingBean
    public ResourceStore resourceStore(ClusterRegistry registry) {
        return new ClusterAwareStore(registry);
    }

    /** 加载配置 — 兼容旧单集群格式和新的 clusters: [...] 格式 */
    private List<ClusterConfig> loadConfigs() {
        String configFile = env.getProperty("k8s.mock.config-file", "config.yaml");
        List<ClusterConfig> configs = new ArrayList<>();

        try {
            // 尝试加载多集群配置
            ClusterConfig.MultiClusterWrapper wrapper = ClusterConfig.loadMulti(configFile);
            if (wrapper != null && wrapper.getClusters() != null && !wrapper.getClusters().isEmpty()) {
                return wrapper.getClusters();
            }
        } catch (Exception e) {
            // 回退到单集群加载
            try {
                ClusterConfig single = ClusterConfig.load(configFile);
                configs.add(single);
            } catch (Exception e2) {
                configs.add(ClusterConfig.defaults());
            }
        }
        return configs;
    }
}

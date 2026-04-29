package com.k8smock.cluster;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 多集群路由Filter — 从URL/Header/Port解析目标集群并设置ThreadLocal
 * 优先级: URL路径 > Header > Port映射 > 默认集群
 *
 * URL前缀 /clusters/{name}/... 会被剥离为 /... 以便Spring MVC路由到对应Controller
 */
@Component
@Order(1)
public class ClusterContextFilter extends OncePerRequestFilter {

    private final ClusterRegistry registry;
    private final Map<Integer, String> portToCluster = new ConcurrentHashMap<>();

    public ClusterContextFilter(ClusterRegistry registry) {
        this.registry = registry;
    }

    public void registerPort(int port, String clusterName) {
        portToCluster.put(port, clusterName);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String clusterName = null;
        String strippedPath = null;

        String path = request.getRequestURI();

        // 1. URL路径前缀: /clusters/{name}/... → 剥离为 /...
        if (path.startsWith("/clusters/")) {
            String after = path.substring("/clusters/".length());
            int slash = after.indexOf('/');
            String name = slash > 0 ? after.substring(0, slash) : after;
            if (registry.get(name) != null) {
                clusterName = name;
                strippedPath = slash > 0 ? after.substring(slash) : "/";
            }
        }

        // 2. Header: X-K8s-Cluster
        if (clusterName == null) {
            String header = request.getHeader("X-K8s-Cluster");
            if (header != null && registry.get(header) != null) {
                clusterName = header;
            }
        }

        // 3. Port映射
        if (clusterName == null) {
            int port = request.getLocalPort();
            String byPort = portToCluster.get(port);
            if (byPort != null) clusterName = byPort;
        }

        // 4. 默认集群
        if (clusterName == null) {
            clusterName = registry.getDefaultName();
        }

        try {
            ClusterContextHolder.setClusterName(clusterName);

            // 如果用URL前缀路由, 包装request剥离前缀
            HttpServletRequest req = request;
            if (strippedPath != null) {
                final String finalPath = strippedPath;
                req = new HttpServletRequestWrapper(request) {
                    @Override public String getRequestURI() { return finalPath; }
                    @Override public String getServletPath() { return finalPath; }
                };
            }
            filterChain.doFilter(req, response);
        } finally {
            ClusterContextHolder.clear();
        }
    }
}

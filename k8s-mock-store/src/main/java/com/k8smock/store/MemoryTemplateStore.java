package com.k8smock.store;

import com.k8smock.model.Template;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/** 内存模式模板存储 — 兼容 EtcdStore 模式 */
public class MemoryTemplateStore implements TemplateStore {
    private final ConcurrentHashMap<String, Template> templates = new ConcurrentHashMap<>();

    @Override
    public List<Template> listAll() {
        return new ArrayList<>(templates.values());
    }

    @Override
    public List<Template> listByResourceKind(String resourceKind) {
        List<Template> result = new ArrayList<>();
        for (Template t : templates.values()) {
            if (resourceKind.equals(t.getResourceKind())) result.add(t);
        }
        return result;
    }

    @Override
    public Template getByName(String name) {
        return templates.get(name);
    }

    @Override
    public Template create(Template template) {
        if (templates.containsKey(template.getName()))
            throw new RuntimeException("Template " + template.getName() + " already exists");
        template.setBuiltin(false);
        templates.put(template.getName(), template);
        return template;
    }

    @Override
    public Template update(String name, Template template) {
        if (!templates.containsKey(name))
            throw new RuntimeException("Template " + name + " not found");
        template.setName(name);
        templates.put(name, template);
        return template;
    }

    @Override
    public void delete(String name) {
        Template t = templates.remove(name);
        if (t != null && t.isBuiltin())
            throw new RuntimeException("Cannot delete builtin template: " + name);
    }

    @Override
    public void init(ResourceStore store) {
        // 初始化内置模板
        for (Template t : createBuiltinTemplates()) {
            templates.putIfAbsent(t.getName(), t);
        }
    }

    private List<Template> createBuiltinTemplates() {
        List<Template> list = new ArrayList<>();
        list.add(tpl("default-pod", "pods", "v1", "workload", "Pod template",
                "{\n  \"metadata\": {\n    \"name\": \"\",\n    \"namespace\": \"default\",\n    \"labels\": {\"app\": \"myapp\"}\n  },\n  \"spec\": {\n    \"containers\": [{\n      \"name\": \"app\",\n      \"image\": \"nginx:latest\",\n      \"ports\": [{\"containerPort\": 80}]\n    }]\n  }\n}"));
        list.add(tpl("default-deployment", "deployments", "apps/v1", "workload", "Deployment template",
                "{\n  \"metadata\": {\n    \"name\": \"\",\n    \"namespace\": \"default\"\n  },\n  \"spec\": {\n    \"replicas\": 3,\n    \"selector\": {\"matchLabels\": {\"app\": \"myapp\"}},\n    \"template\": {\n      \"metadata\": {\"labels\": {\"app\": \"myapp\"}},\n      \"spec\": {\n        \"containers\": [{\"name\": \"app\",\"image\": \"nginx:latest\",\"ports\": [{\"containerPort\": 80}]}]\n      }\n    }\n  }\n}"));
        list.add(tpl("default-service", "services", "v1", "network", "Service template",
                "{\n  \"metadata\": {\"name\": \"\",\"namespace\": \"default\"},\n  \"spec\": {\"type\": \"ClusterIP\",\"selector\": {\"app\": \"myapp\"},\"ports\": [{\"port\": 80,\"targetPort\": 80}]}\n}"));
        list.add(tpl("default-configmap", "configmaps", "v1", "config", "ConfigMap template",
                "{\n  \"metadata\": {\"name\": \"\",\"namespace\": \"default\"},\n  \"data\": {\"key\": \"value\"}\n}"));
        list.add(tpl("default-secret", "secrets", "v1", "config", "Secret template",
                "{\n  \"metadata\": {\"name\": \"\",\"namespace\": \"default\"},\n  \"type\": \"Opaque\",\n  \"data\": {}\n}"));
        list.add(tpl("default-job", "jobs", "batch/v1", "batch", "Job template",
                "{\n  \"metadata\": {\"name\": \"\",\"namespace\": \"default\"},\n  \"spec\": {\"completions\": 1,\"template\": {\"spec\": {\"containers\": [{\"name\": \"job\",\"image\": \"busybox\",\"command\": [\"echo\",\"hello\"]}],\"restartPolicy\": \"Never\"}}}\n}"));
        list.add(tpl("default-cronjob", "cronjobs", "batch/v1", "batch", "CronJob template",
                "{\n  \"metadata\": {\"name\": \"\",\"namespace\": \"default\"},\n  \"spec\": {\"schedule\": \"*/5 * * * *\",\"jobTemplate\": {\"spec\": {\"template\": {\"spec\": {\"containers\": [{\"name\": \"cron\",\"image\": \"busybox\",\"command\": [\"date\"]}],\"restartPolicy\": \"Never\"}}}}}\n}"));
        list.add(tpl("default-ingress", "ingresses", "networking.k8s.io/v1", "network", "Ingress template",
                "{\n  \"metadata\": {\"name\": \"\",\"namespace\": \"default\"},\n  \"spec\": {\"rules\": [{\"host\": \"example.com\",\"http\": {\"paths\": [{\"path\": \"/\",\"pathType\": \"Prefix\",\"backend\": {\"service\": {\"name\": \"\",\"port\": {\"number\": 80}}}}]}}]}\n}"));
        list.add(tpl("default-statefulset", "statefulsets", "apps/v1", "workload", "StatefulSet template",
                "{\n  \"metadata\": {\"name\": \"\",\"namespace\": \"default\"},\n  \"spec\": {\"replicas\": 3,\"serviceName\": \"\",\"selector\": {\"matchLabels\": {\"app\": \"myapp\"}},\"template\": {\"metadata\": {\"labels\": {\"app\": \"myapp\"}},\"spec\": {\"containers\": [{\"name\": \"app\",\"image\": \"nginx:latest\"}]}}}\n}"));
        list.add(tpl("default-daemonset", "daemonsets", "apps/v1", "workload", "DaemonSet template",
                "{\n  \"metadata\": {\"name\": \"\",\"namespace\": \"default\"},\n  \"spec\": {\"selector\": {\"matchLabels\": {\"app\": \"agent\"}},\"template\": {\"metadata\": {\"labels\": {\"app\": \"agent\"}},\"spec\": {\"containers\": [{\"name\": \"agent\",\"image\": \"fluentd:latest\"}]}}}\n}"));
        list.add(tpl("default-pvc", "persistentvolumeclaims", "v1", "storage", "PVC template",
                "{\n  \"metadata\": {\"name\": \"\",\"namespace\": \"default\"},\n  \"spec\": {\"accessModes\": [\"ReadWriteOnce\"],\"resources\": {\"requests\": {\"storage\": \"1Gi\"}}}\n}"));
        list.add(tpl("default-role", "roles", "rbac.authorization.k8s.io/v1", "rbac", "Role template",
                "{\n  \"metadata\": {\"name\": \"\",\"namespace\": \"default\"},\n  \"rules\": [{\"apiGroups\": [\"\"],\"resources\": [\"pods\"],\"verbs\": [\"get\",\"list\",\"watch\"]}]\n}"));
        list.add(tpl("default-clusterrole", "clusterroles", "rbac.authorization.k8s.io/v1", "rbac", "ClusterRole template",
                "{\n  \"metadata\": {\"name\": \"\"},\n  \"rules\": [{\"apiGroups\": [\"*\"],\"resources\": [\"*\"],\"verbs\": [\"get\",\"list\"]}]\n}"));
        list.add(tpl("default-hpa", "horizontalpodautoscalers", "autoscaling/v1", "workload", "HPA template",
                "{\n  \"metadata\": {\"name\": \"\",\"namespace\": \"default\"},\n  \"spec\": {\"scaleTargetRef\": {\"apiVersion\": \"apps/v1\",\"kind\": \"Deployment\",\"name\": \"\"},\"minReplicas\": 1,\"maxReplicas\": 10}\n}"));
        return list;
    }

    private Template tpl(String name, String kind, String apiVersion, String category, String desc, String content) {
        Template t = new Template();
        t.setName(name);
        t.setResourceKind(kind);
        t.setResourceApiVersion(apiVersion);
        t.setCategory(category);
        t.setDescription(desc);
        t.setContent(content);
        t.setBuiltin(true);
        return t;
    }
}

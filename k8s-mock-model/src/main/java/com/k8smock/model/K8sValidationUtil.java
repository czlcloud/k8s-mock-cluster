package com.k8smock.model;

import java.util.regex.Pattern;

/**
 * K8s资源命名与字段校验工具
 * 遵循 RFC 1123 DNS Subdomain / DNS Label 规范
 */
public class K8sValidationUtil {

    // DNS Subdomain: 最长253, 小写字母数字 + '-' + '.', 以字母数字开头结尾
    private static final Pattern DNS_SUBDOMAIN = Pattern.compile("^[a-z0-9]([a-z0-9.-]*[a-z0-9])?$");
    // DNS Label: 最长63, 小写字母数字 + '-', 以字母数字开头结尾
    private static final Pattern DNS_LABEL = Pattern.compile("^[a-z0-9]([a-z0-9-]*[a-z0-9])?$");
    // K8s资源量格式: e.g. "1Gi", "500Mi", "100m", "2"
    private static final Pattern RESOURCE_QTY = Pattern.compile("^[0-9]+(\\.[0-9]+)?(m|Ki|Mi|Gi|Ti|Pi|Ei)?$");

    // ===== 名称校验 =====

    public static String validateName(String name, String resourceType) {
        if (name == null || name.isEmpty())
            throw new IllegalArgumentException(resourceType + ".metadata.name is required");
        if (name.length() > 253)
            throw new IllegalArgumentException(resourceType + ".metadata.name exceeds 253 chars: " + name);
        if (!DNS_SUBDOMAIN.matcher(name).matches())
            throw new IllegalArgumentException(resourceType + ".metadata.name '" + name +
                    "' is invalid: must be lowercase alphanumeric, '-' or '.', start/end with alphanumeric");
        // 每段不超过63
        for (String seg : name.split("\\.")) {
            if (seg.length() > 63)
                throw new IllegalArgumentException(resourceType + ".metadata.name segment '" + seg + "' exceeds 63 chars");
        }
        return name;
    }

    /** 严格要求 DNS Label 的名称 (如容器名) */
    public static String validateLabelName(String name, String field) {
        if (name == null || name.isEmpty())
            throw new IllegalArgumentException(field + " is required");
        if (name.length() > 63)
            throw new IllegalArgumentException(field + " exceeds 63 chars: " + name);
        if (!DNS_LABEL.matcher(name).matches())
            throw new IllegalArgumentException(field + " '" + name +
                    "' is invalid: must be lowercase alphanumeric or '-', start/end with alphanumeric");
        return name;
    }

    public static String validateNamespace(String ns) {
        if (ns == null || ns.isEmpty()) return "default";
        if (ns.length() > 63)
            throw new IllegalArgumentException("namespace exceeds 63 chars: " + ns);
        if (!DNS_LABEL.matcher(ns).matches())
            throw new IllegalArgumentException("namespace '" + ns + "' is invalid");
        return ns;
    }

    // ===== 端口校验 =====
    public static int validatePort(int port, String field) {
        if (port < 1 || port > 65535)
            throw new IllegalArgumentException(field + " must be 1~65535, got: " + port);
        return port;
    }

    // ===== 资源量校验 =====
    public static String validateResourceQuantity(String qty, String field) {
        if (qty == null || qty.isEmpty()) return qty;
        if (!RESOURCE_QTY.matcher(qty).matches())
            throw new IllegalArgumentException(field + " invalid format: " + qty + " (e.g. 1Gi, 500Mi, 100m)");
        return qty;
    }

    // ===== 资源专用校验 =====

    public static void validatePod(Pod pod) {
        validateName(pod.getMetadata().getName(), "Pod");
        if (pod.getSpec().getContainers() == null || pod.getSpec().getContainers().isEmpty())
            throw new IllegalArgumentException("Pod must have at least 1 container");
        for (Pod.Container c : pod.getSpec().getContainers()) {
            validateLabelName(c.getName(), "Container.name");
        }
    }

    public static void validateService(Service svc) {
        validateName(svc.getMetadata().getName(), "Service");
        if (svc.getSpec().getPorts() != null) {
            for (Service.ServicePort p : svc.getSpec().getPorts()) {
                validatePort(p.getPort(), "Service.spec.ports.port");
                if (p.getTargetPort() > 0) validatePort(p.getTargetPort(), "Service.spec.ports.targetPort");
                if (p.getNodePort() > 0) validatePort(p.getNodePort(), "Service.spec.ports.nodePort");
            }
        }
        String type = svc.getSpec().getType();
        if (type != null && !type.matches("ClusterIP|NodePort|LoadBalancer|ExternalName"))
            throw new IllegalArgumentException("Service type invalid: " + type);
    }

    public static void validateDeployment(Deployment deploy) {
        validateName(deploy.getMetadata().getName(), "Deployment");
        if (deploy.getSpec().getReplicas() < 0)
            throw new IllegalArgumentException("Deployment replicas must be >= 0");
        if (deploy.getSpec().getSelector() == null || deploy.getSpec().getSelector().isEmpty())
            throw new IllegalArgumentException("Deployment selector is required");
    }

    public static void validateJob(Job job) {
        validateName(job.getMetadata().getName(), "Job");
        if (job.getSpec().getCompletions() < 1)
            throw new IllegalArgumentException("Job completions must be >= 1");
    }

    public static void validateCronJob(CronJob cj) {
        validateName(cj.getMetadata().getName(), "CronJob");
        if (cj.getSpec().getSchedule() == null || cj.getSpec().getSchedule().isEmpty())
            throw new IllegalArgumentException("CronJob schedule is required");
    }

    public static void validateHPA(HorizontalPodAutoscaler hpa) {
        validateName(hpa.getMetadata().getName(), "HPA");
        if (hpa.getSpec().getMinReplicas() < 1)
            throw new IllegalArgumentException("HPA minReplicas must be >= 1");
        if (hpa.getSpec().getMaxReplicas() < hpa.getSpec().getMinReplicas())
            throw new IllegalArgumentException("HPA maxReplicas must be >= minReplicas");
    }

    public static void validateConfigMap(ConfigMap cm) {
        validateName(cm.getMetadata().getName(), "ConfigMap");
        if (cm.getData() != null) {
            for (String key : cm.getData().keySet()) {
                if (!DNS_SUBDOMAIN.matcher(key).matches())
                    throw new IllegalArgumentException("ConfigMap data key '" + key + "' is invalid");
            }
        }
    }

    /** 通用资源入口 — 根据 Kind 路由到专用校验 */
    public static void validate(Object resource) {
        if (resource instanceof Pod) validatePod((Pod) resource);
        else if (resource instanceof Service) validateService((Service) resource);
        else if (resource instanceof Deployment) validateDeployment((Deployment) resource);
        else if (resource instanceof Job) validateJob((Job) resource);
        else if (resource instanceof CronJob) validateCronJob((CronJob) resource);
        else if (resource instanceof HorizontalPodAutoscaler) validateHPA((HorizontalPodAutoscaler) resource);
        else if (resource instanceof ConfigMap) validateConfigMap((ConfigMap) resource);
        else if (resource instanceof K8sResource) {
            K8sResource r = (K8sResource) resource;
            validateName(r.getMetadata().getName(), r.getKind());
        }
    }
}

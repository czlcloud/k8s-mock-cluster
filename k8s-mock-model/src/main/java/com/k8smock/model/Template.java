package com.k8smock.model;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * 资源Schema模板 — 定义K8s资源的JSON结构和默认值，非K8s资源对象
 * 独立存储于 k8s_resource_templates 表
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Template {
    private Long id;
    private String name;                 // 模板名称
    private String resourceKind;         // 目标资源类型: pods, deployments, services...
    private String resourceApiVersion;   // API版本: v1, apps/v1, batch/v1...
    private String description;          // 描述
    private String content;              // JSON schema / 默认值内容
    private String category;             // 分类: workload, network, config, storage, rbac, batch
    private boolean namespaced = true;   // 是否命名空间级资源
    private boolean builtin;             // 是否内置模板
    private String createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getResourceKind() { return resourceKind; }
    public void setResourceKind(String resourceKind) { this.resourceKind = resourceKind; }
    public String getResourceApiVersion() { return resourceApiVersion; }
    public void setResourceApiVersion(String resourceApiVersion) { this.resourceApiVersion = resourceApiVersion; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public boolean isNamespaced() { return namespaced; }
    public void setNamespaced(boolean namespaced) { this.namespaced = namespaced; }
    public boolean isBuiltin() { return builtin; }
    public void setBuiltin(boolean builtin) { this.builtin = builtin; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}

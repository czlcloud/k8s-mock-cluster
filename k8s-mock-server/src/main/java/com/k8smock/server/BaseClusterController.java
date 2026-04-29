package com.k8smock.server;

import com.k8smock.model.K8sResource;
import com.k8smock.model.K8sResourceList;
import com.k8smock.model.K8sValidationUtil;
import com.k8smock.store.ResourceStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 集群作用域K8s资源的泛型CRUD Controller基类（无命名空间）
 */
public abstract class BaseClusterController<T extends K8sResource> {

    @Autowired
    protected ResourceStore store;

    protected abstract String getKind();
    protected abstract Class<T> getModelClass();
    protected abstract String getApiVersion();

    @GetMapping
    public K8sResourceList<Object> list() {
        List<Object> items = store.listAll(getKind());
        return new K8sResourceList<>(getKind().substring(0,1).toUpperCase() + getKind().substring(1) + "List",
                getApiVersion(), items);
    }

    @GetMapping("/{name}")
    public ResponseEntity<?> get(@PathVariable String name) {
        try {
            return ResponseEntity.ok(store.get(getKind(), "", name));
        } catch (RuntimeException e) {
            return jsonError(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody T resource) {
        try {
            K8sValidationUtil.validateName(resource.getMetadata().getName(), resource.getKind());
            K8sValidationUtil.validate(resource);
            if (resource.getMetadata().getCreationTimestamp() == null) {
                resource.getMetadata().setCreationTimestamp(Instant.now());
            }
            beforeCreate(resource);
            store.create(getKind(), "", resource.getMetadata().getName(), resource);
            afterCreate(resource);
            return ResponseEntity.status(HttpStatus.CREATED).body(resource);
        } catch (IllegalArgumentException e) {
            return jsonError(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (RuntimeException e) {
            return jsonError(HttpStatus.CONFLICT, e.getMessage());
        }
    }

    @PutMapping("/{name}")
    public ResponseEntity<?> update(@PathVariable String name, @RequestBody T resource) {
        try {
            resource.getMetadata().setName(name);
            store.update(getKind(), "", name, resource);
            return ResponseEntity.ok(resource);
        } catch (RuntimeException e) {
            return jsonError(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @PatchMapping("/{name}")
    public ResponseEntity<?> patch(@PathVariable String name, @RequestBody Map<String, Object> patchBody) {
        try {
            Object existing = store.get(getKind(), "", name);
            @SuppressWarnings("unchecked")
            Map<String, Object> existingMap = mapper.convertValue(existing, Map.class);
            existingMap.putAll(patchBody);
            Object merged = mapper.convertValue(existingMap, getModelClass());
            store.update(getKind(), "", name, merged);
            return ResponseEntity.ok(merged);
        } catch (RuntimeException e) {
            return jsonError(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @DeleteMapping("/{name}")
    public ResponseEntity<?> delete(@PathVariable String name) {
        try {
            store.delete(getKind(), "", name);
            Map<String, String> result = new HashMap<>();
            result.put("status", "deleted");
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return jsonError(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    protected void beforeCreate(T resource) {}
    protected void afterCreate(T resource) {}
    protected ObjectMapper mapper = new ObjectMapper();

    private ResponseEntity<Map<String, Object>> jsonError(HttpStatus status, String msg) {
        Map<String, Object> body = new HashMap<>();
        body.put("error", msg);
        body.put("status", status.value());
        return ResponseEntity.status(status).body(body);
    }
}

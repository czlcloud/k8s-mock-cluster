package com.k8smock.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.k8smock.model.Template;
import com.k8smock.store.TemplateStore;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/templates")
public class TemplateController {

    private static final ObjectMapper JSON = new ObjectMapper();
    private static final ObjectMapper YAML = new ObjectMapper(new YAMLFactory());

    private final TemplateStore templateStore;

    public TemplateController(TemplateStore templateStore) {
        this.templateStore = templateStore;
    }

    /** 列出模板，支持 ?format=yaml 返回YAML格式content */
    @GetMapping
    public List<Map<String, Object>> list(@RequestParam(required = false) String resourceKind,
                                           @RequestParam(required = false, defaultValue = "json") String format) {
        List<Template> templates;
        if (resourceKind != null && !resourceKind.isEmpty()) {
            templates = templateStore.listByResourceKind(resourceKind);
        } else {
            templates = templateStore.listAll();
        }
        List<Map<String, Object>> result = new ArrayList<>();
        for (Template t : templates) {
            result.add(toMap(t, format));
        }
        return result;
    }

    @GetMapping("/{name}")
    public Map<String, Object> get(@PathVariable String name,
                                    @RequestParam(required = false, defaultValue = "json") String format) {
        Template t = templateStore.getByName(name);
        if (t == null) throw new RuntimeException("Template not found: " + name);
        return toMap(t, format);
    }

    @PostMapping
    public Map<String, Object> create(@RequestBody Map<String, Object> body,
                                       @RequestParam(required = false, defaultValue = "json") String format) {
        try {
            Template template = fromMap(body);
            Template created = templateStore.create(template);
            return toMap(created, format);
        } catch (RuntimeException e) {
            Map<String, Object> err = new HashMap<>();
            err.put("error", e.getMessage());
            return err;
        }
    }

    @PutMapping("/{name}")
    public Map<String, Object> update(@PathVariable String name, @RequestBody Map<String, Object> body,
                                       @RequestParam(required = false, defaultValue = "json") String format) {
        try {
            String newName = (String) body.get("newName");
            Template template = fromMap(body);

            if (newName != null && !newName.isEmpty() && !newName.equals(name)) {
                Template existing = templateStore.getByName(name);
                if (existing == null) throw new RuntimeException("Template not found: " + name);
                if (existing.isBuiltin()) throw new RuntimeException("Cannot rename builtin template");
                template.setName(newName);
                templateStore.create(template);
                templateStore.delete(name);
                return toMap(templateStore.getByName(newName), format);
            }

            Template updated = templateStore.update(name, template);
            return toMap(updated, format);
        } catch (RuntimeException e) {
            Map<String, Object> err = new HashMap<>();
            err.put("error", e.getMessage());
            return err;
        }
    }

    @DeleteMapping("/{name}")
    public Map<String, String> delete(@PathVariable String name) {
        templateStore.delete(name);
        Map<String, String> m = new HashMap<>();
        m.put("status", "deleted");
        return m;
    }

    /** 格式化内容: POST /api/templates/format { content: "...", inputFormat: "yaml", outputFormat: "json" } */
    @PostMapping("/format")
    public Map<String, Object> format(@RequestBody Map<String, String> body) {
        String content = body.get("content");
        String inputFormat = body.getOrDefault("inputFormat", "json");
        String outputFormat = body.getOrDefault("outputFormat", "json");

        try {
            Object parsed;
            if ("yaml".equalsIgnoreCase(inputFormat)) {
                parsed = YAML.readValue(content, Object.class);
            } else {
                parsed = JSON.readValue(content, Object.class);
            }

            String formatted;
            if ("yaml".equalsIgnoreCase(outputFormat)) {
                formatted = YAML.writerWithDefaultPrettyPrinter().writeValueAsString(parsed);
            } else {
                formatted = JSON.writerWithDefaultPrettyPrinter().writeValueAsString(parsed);
            }

            Map<String, Object> result = new HashMap<>();
            result.put("content", formatted);
            result.put("format", outputFormat);
            return result;
        } catch (Exception e) {
            Map<String, Object> err = new HashMap<>();
            err.put("error", "Format error: " + e.getMessage());
            err.put("format", outputFormat);
            return err;
        }
    }

    // ===== helpers =====

    /** Template → response map, 根据format转换content */
    private Map<String, Object> toMap(Template t, String format) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("name", t.getName());
        m.put("resourceKind", t.getResourceKind());
        m.put("resourceApiVersion", t.getResourceApiVersion());
        m.put("description", t.getDescription());
        m.put("category", t.getCategory());
        m.put("namespaced", t.isNamespaced());
        m.put("builtin", t.isBuiltin());

        String content = t.getContent();
        if (content != null && "yaml".equalsIgnoreCase(format)) {
            try {
                Object obj = JSON.readValue(content, Object.class);
                content = YAML.writerWithDefaultPrettyPrinter().writeValueAsString(obj);
            } catch (Exception ignored) {}
        } else if (content != null && "json".equalsIgnoreCase(format)) {
            try {
                Object obj = JSON.readValue(content, Object.class);
                content = JSON.writerWithDefaultPrettyPrinter().writeValueAsString(obj);
            } catch (Exception ignored) {}
        }
        m.put("content", content);
        return m;
    }

    /** Request body → Template, YAML内容自动转JSON存储 */
    private Template fromMap(Map<String, Object> body) {
        Template t = new Template();
        t.setName((String) body.get("name"));
        t.setResourceKind((String) body.get("resourceKind"));
        t.setResourceApiVersion((String) body.getOrDefault("resourceApiVersion", "v1"));
        t.setDescription((String) body.get("description"));
        t.setCategory((String) body.getOrDefault("category", "custom"));
        t.setNamespaced(body.containsKey("namespaced") ? (Boolean) body.get("namespaced") : true);

        String content = (String) body.get("content");
        String inputFormat = (String) body.getOrDefault("inputFormat", "json");

        if (content != null && "yaml".equalsIgnoreCase(inputFormat)) {
            try {
                Object obj = YAML.readValue(content, Object.class);
                content = JSON.writeValueAsString(obj);
            } catch (Exception e) {
                throw new RuntimeException("Invalid YAML: " + e.getMessage());
            }
        }
        t.setContent(content);
        return t;
    }
}

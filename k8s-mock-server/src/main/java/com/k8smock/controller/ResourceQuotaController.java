package com.k8smock.controller;
import com.k8smock.model.ResourceQuota;
import com.k8smock.server.BaseNamespacedController;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/v1/namespaces/{namespace}/resourcequotas")
public class ResourceQuotaController extends BaseNamespacedController<ResourceQuota> {
    @Override protected String getKind() { return "resourcequotas"; }
    @Override protected Class<ResourceQuota> getModelClass() { return ResourceQuota.class; }
    @Override protected String getApiVersion() { return "v1"; }
}

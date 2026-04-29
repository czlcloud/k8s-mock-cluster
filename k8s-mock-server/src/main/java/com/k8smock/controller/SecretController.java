package com.k8smock.controller;
import com.k8smock.model.Secret;
import com.k8smock.server.BaseNamespacedController;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/v1/namespaces/{namespace}/secrets")
public class SecretController extends BaseNamespacedController<Secret> {
    @Override protected String getKind() { return "secrets"; }
    @Override protected Class<Secret> getModelClass() { return Secret.class; }
    @Override protected String getApiVersion() { return "v1"; }
}

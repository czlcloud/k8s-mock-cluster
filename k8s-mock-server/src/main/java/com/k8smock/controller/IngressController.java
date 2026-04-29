package com.k8smock.controller;
import com.k8smock.model.Ingress;
import com.k8smock.server.BaseNamespacedController;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/apis/networking.k8s.io/v1/namespaces/{namespace}/ingresses")
public class IngressController extends BaseNamespacedController<Ingress> {
    @Override protected String getKind() { return "ingresses"; }
    @Override protected Class<Ingress> getModelClass() { return Ingress.class; }
    @Override protected String getApiVersion() { return "networking.k8s.io/v1"; }
}

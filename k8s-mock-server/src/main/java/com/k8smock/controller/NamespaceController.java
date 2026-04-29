package com.k8smock.controller;
import com.k8smock.model.Namespace;
import com.k8smock.server.BaseClusterController;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/v1/namespaces")
public class NamespaceController extends BaseClusterController<Namespace> {
    @Override protected String getKind() { return "namespaces"; }
    @Override protected Class<Namespace> getModelClass() { return Namespace.class; }
    @Override protected String getApiVersion() { return "v1"; }
}

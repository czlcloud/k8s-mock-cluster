package com.k8smock.controller;
import com.k8smock.model.Deployment;
import com.k8smock.server.BaseNamespacedController;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/apis/apps/v1/namespaces/{namespace}/deployments")
public class DeploymentController extends BaseNamespacedController<Deployment> {
    @Override protected String getKind() { return "deployments"; }
    @Override protected Class<Deployment> getModelClass() { return Deployment.class; }
    @Override protected String getApiVersion() { return "apps/v1"; }
}

package com.k8smock.controller;
import com.k8smock.model.Pod;
import com.k8smock.server.BaseNamespacedController;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/v1/namespaces/{namespace}/pods")
public class PodController extends BaseNamespacedController<Pod> {
    @Override protected String getKind() { return "pods"; }
    @Override protected Class<Pod> getModelClass() { return Pod.class; }
    @Override protected String getApiVersion() { return "v1"; }
}

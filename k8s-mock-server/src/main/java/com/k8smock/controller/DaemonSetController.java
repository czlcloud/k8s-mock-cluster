package com.k8smock.controller;
import com.k8smock.model.DaemonSet;
import com.k8smock.server.BaseNamespacedController;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/apis/apps/v1/namespaces/{namespace}/daemonsets")
public class DaemonSetController extends BaseNamespacedController<DaemonSet> {
    @Override protected String getKind() { return "daemonsets"; }
    @Override protected Class<DaemonSet> getModelClass() { return DaemonSet.class; }
    @Override protected String getApiVersion() { return "apps/v1"; }
}

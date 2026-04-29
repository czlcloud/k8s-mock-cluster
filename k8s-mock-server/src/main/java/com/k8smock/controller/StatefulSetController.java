package com.k8smock.controller;
import com.k8smock.model.StatefulSet;
import com.k8smock.server.BaseNamespacedController;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/apis/apps/v1/namespaces/{namespace}/statefulsets")
public class StatefulSetController extends BaseNamespacedController<StatefulSet> {
    @Override protected String getKind() { return "statefulsets"; }
    @Override protected Class<StatefulSet> getModelClass() { return StatefulSet.class; }
    @Override protected String getApiVersion() { return "apps/v1"; }
}

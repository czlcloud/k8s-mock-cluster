package com.k8smock.controller;
import com.k8smock.model.ReplicaSet;
import com.k8smock.server.BaseNamespacedController;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/apis/apps/v1/namespaces/{namespace}/replicasets")
public class ReplicaSetController extends BaseNamespacedController<ReplicaSet> {
    @Override protected String getKind() { return "replicasets"; }
    @Override protected Class<ReplicaSet> getModelClass() { return ReplicaSet.class; }
    @Override protected String getApiVersion() { return "apps/v1"; }
}

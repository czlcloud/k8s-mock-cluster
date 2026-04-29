package com.k8smock.controller;
import com.k8smock.model.ClusterRole;
import com.k8smock.server.BaseClusterController;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/apis/rbac.authorization.k8s.io/v1/clusterroles")
public class ClusterRoleController extends BaseClusterController<ClusterRole> {
    @Override protected String getKind() { return "clusterroles"; }
    @Override protected Class<ClusterRole> getModelClass() { return ClusterRole.class; }
    @Override protected String getApiVersion() { return "rbac.authorization.k8s.io/v1"; }
}

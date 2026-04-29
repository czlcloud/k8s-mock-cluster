package com.k8smock.controller;
import com.k8smock.model.ClusterRoleBinding;
import com.k8smock.server.BaseClusterController;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/apis/rbac.authorization.k8s.io/v1/clusterrolebindings")
public class ClusterRoleBindingController extends BaseClusterController<ClusterRoleBinding> {
    @Override protected String getKind() { return "clusterrolebindings"; }
    @Override protected Class<ClusterRoleBinding> getModelClass() { return ClusterRoleBinding.class; }
    @Override protected String getApiVersion() { return "rbac.authorization.k8s.io/v1"; }
}

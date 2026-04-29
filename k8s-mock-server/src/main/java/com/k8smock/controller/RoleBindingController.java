package com.k8smock.controller;
import com.k8smock.model.RoleBinding;
import com.k8smock.server.BaseNamespacedController;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/apis/rbac.authorization.k8s.io/v1/namespaces/{namespace}/rolebindings")
public class RoleBindingController extends BaseNamespacedController<RoleBinding> {
    @Override protected String getKind() { return "rolebindings"; }
    @Override protected Class<RoleBinding> getModelClass() { return RoleBinding.class; }
    @Override protected String getApiVersion() { return "rbac.authorization.k8s.io/v1"; }
}

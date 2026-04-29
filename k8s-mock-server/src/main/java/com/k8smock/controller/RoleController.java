package com.k8smock.controller;
import com.k8smock.model.Role;
import com.k8smock.server.BaseNamespacedController;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/apis/rbac.authorization.k8s.io/v1/namespaces/{namespace}/roles")
public class RoleController extends BaseNamespacedController<Role> {
    @Override protected String getKind() { return "roles"; }
    @Override protected Class<Role> getModelClass() { return Role.class; }
    @Override protected String getApiVersion() { return "rbac.authorization.k8s.io/v1"; }
}

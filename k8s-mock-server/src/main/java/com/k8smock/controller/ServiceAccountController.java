package com.k8smock.controller;
import com.k8smock.model.ServiceAccount;
import com.k8smock.server.BaseNamespacedController;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/v1/namespaces/{namespace}/serviceaccounts")
public class ServiceAccountController extends BaseNamespacedController<ServiceAccount> {
    @Override protected String getKind() { return "serviceaccounts"; }
    @Override protected Class<ServiceAccount> getModelClass() { return ServiceAccount.class; }
    @Override protected String getApiVersion() { return "v1"; }
}

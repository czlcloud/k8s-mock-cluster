package com.k8smock.controller;
import com.k8smock.model.NetworkPolicy;
import com.k8smock.server.BaseNamespacedController;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/apis/networking.k8s.io/v1/namespaces/{namespace}/networkpolicies")
public class NetworkPolicyController extends BaseNamespacedController<NetworkPolicy> {
    @Override protected String getKind() { return "networkpolicies"; }
    @Override protected Class<NetworkPolicy> getModelClass() { return NetworkPolicy.class; }
    @Override protected String getApiVersion() { return "networking.k8s.io/v1"; }
}

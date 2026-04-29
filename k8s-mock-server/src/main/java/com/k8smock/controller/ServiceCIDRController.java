package com.k8smock.controller;
import com.k8smock.model.ServiceCIDR;
import com.k8smock.server.BaseClusterController;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/apis/networking.k8s.io/v1alpha1/servicecidrs")
public class ServiceCIDRController extends BaseClusterController<ServiceCIDR> {
    @Override protected String getKind() { return "servicecidrs"; }
    @Override protected Class<ServiceCIDR> getModelClass() { return ServiceCIDR.class; }
    @Override protected String getApiVersion() { return "networking.k8s.io/v1alpha1"; }
}

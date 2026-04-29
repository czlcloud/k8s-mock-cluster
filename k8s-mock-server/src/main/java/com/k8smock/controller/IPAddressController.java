package com.k8smock.controller;
import com.k8smock.model.IPAddress;
import com.k8smock.server.BaseClusterController;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/apis/networking.k8s.io/v1alpha1/ipaddresses")
public class IPAddressController extends BaseClusterController<IPAddress> {
    @Override protected String getKind() { return "ipaddresses"; }
    @Override protected Class<IPAddress> getModelClass() { return IPAddress.class; }
    @Override protected String getApiVersion() { return "networking.k8s.io/v1alpha1"; }
}

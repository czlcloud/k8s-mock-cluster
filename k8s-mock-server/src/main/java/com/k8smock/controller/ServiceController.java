package com.k8smock.controller;
import com.k8smock.model.Service;
import com.k8smock.server.BaseNamespacedController;
import org.springframework.web.bind.annotation.*;
import java.util.concurrent.atomic.AtomicInteger;
@RestController
@RequestMapping("/api/v1/namespaces/{namespace}/services")
public class ServiceController extends BaseNamespacedController<Service> {
    private final AtomicInteger clusterIP = new AtomicInteger(100);
    @Override protected String getKind() { return "services"; }
    @Override protected Class<Service> getModelClass() { return Service.class; }
    @Override protected String getApiVersion() { return "v1"; }
    @Override protected void beforeCreate(Service svc) {
        if (svc.getSpec().getClusterIP() == null && !"ExternalName".equals(svc.getSpec().getType())) {
            svc.getSpec().setClusterIP("10.96.0." + clusterIP.incrementAndGet());
        }
    }
}

package com.k8smock.controller;
import com.k8smock.model.Endpoints;
import com.k8smock.server.BaseNamespacedController;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/v1/namespaces/{namespace}/endpoints")
public class EndpointsController extends BaseNamespacedController<Endpoints> {
    @Override protected String getKind() { return "endpoints"; }
    @Override protected Class<Endpoints> getModelClass() { return Endpoints.class; }
    @Override protected String getApiVersion() { return "v1"; }
}

package com.k8smock.controller;
import com.k8smock.model.HorizontalPodAutoscaler;
import com.k8smock.server.BaseNamespacedController;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/apis/autoscaling/v1/namespaces/{namespace}/horizontalpodautoscalers")
public class HPAController extends BaseNamespacedController<HorizontalPodAutoscaler> {
    @Override protected String getKind() { return "horizontalpodautoscalers"; }
    @Override protected Class<HorizontalPodAutoscaler> getModelClass() { return HorizontalPodAutoscaler.class; }
    @Override protected String getApiVersion() { return "autoscaling/v1"; }
}

package com.k8smock.controller;
import com.k8smock.model.PersistentVolumeClaim;
import com.k8smock.server.BaseNamespacedController;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/v1/namespaces/{namespace}/persistentvolumeclaims")
public class PersistentVolumeClaimController extends BaseNamespacedController<PersistentVolumeClaim> {
    @Override protected String getKind() { return "persistentvolumeclaims"; }
    @Override protected Class<PersistentVolumeClaim> getModelClass() { return PersistentVolumeClaim.class; }
    @Override protected String getApiVersion() { return "v1"; }
}

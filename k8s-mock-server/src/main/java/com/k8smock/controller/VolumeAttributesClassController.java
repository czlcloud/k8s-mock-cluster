package com.k8smock.controller;
import com.k8smock.model.VolumeAttributesClass;
import com.k8smock.server.BaseClusterController;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/apis/storage.k8s.io/v1alpha1/volumeattributesclasses")
public class VolumeAttributesClassController extends BaseClusterController<VolumeAttributesClass> {
    @Override protected String getKind() { return "volumeattributesclasses"; }
    @Override protected Class<VolumeAttributesClass> getModelClass() { return VolumeAttributesClass.class; }
    @Override protected String getApiVersion() { return "storage.k8s.io/v1alpha1"; }
}

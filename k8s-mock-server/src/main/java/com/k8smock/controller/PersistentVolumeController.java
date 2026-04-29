package com.k8smock.controller;
import com.k8smock.model.PersistentVolume;
import com.k8smock.server.BaseClusterController;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/v1/persistentvolumes")
public class PersistentVolumeController extends BaseClusterController<PersistentVolume> {
    @Override protected String getKind() { return "persistentvolumes"; }
    @Override protected Class<PersistentVolume> getModelClass() { return PersistentVolume.class; }
    @Override protected String getApiVersion() { return "v1"; }
}

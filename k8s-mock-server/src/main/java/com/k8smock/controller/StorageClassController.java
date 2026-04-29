package com.k8smock.controller;
import com.k8smock.model.StorageClass;
import com.k8smock.server.BaseClusterController;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/apis/storage.k8s.io/v1/storageclasses")
public class StorageClassController extends BaseClusterController<StorageClass> {
    @Override protected String getKind() { return "storageclasses"; }
    @Override protected Class<StorageClass> getModelClass() { return StorageClass.class; }
    @Override protected String getApiVersion() { return "storage.k8s.io/v1"; }
}

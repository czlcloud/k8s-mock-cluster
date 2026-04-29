package com.k8smock.controller;
import com.k8smock.model.CronJob;
import com.k8smock.server.BaseNamespacedController;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/apis/batch/v1/namespaces/{namespace}/cronjobs")
public class CronJobController extends BaseNamespacedController<CronJob> {
    @Override protected String getKind() { return "cronjobs"; }
    @Override protected Class<CronJob> getModelClass() { return CronJob.class; }
    @Override protected String getApiVersion() { return "batch/v1"; }
}

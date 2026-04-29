package com.k8smock.controller;
import com.k8smock.model.Job;
import com.k8smock.server.BaseNamespacedController;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/apis/batch/v1/namespaces/{namespace}/jobs")
public class JobController extends BaseNamespacedController<Job> {
    @Override protected String getKind() { return "jobs"; }
    @Override protected Class<Job> getModelClass() { return Job.class; }
    @Override protected String getApiVersion() { return "batch/v1"; }
}

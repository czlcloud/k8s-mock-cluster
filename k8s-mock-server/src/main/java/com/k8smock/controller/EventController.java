package com.k8smock.controller;
import com.k8smock.model.Event;
import com.k8smock.server.BaseNamespacedController;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/v1/namespaces/{namespace}/events")
public class EventController extends BaseNamespacedController<Event> {
    @Override protected String getKind() { return "events"; }
    @Override protected Class<Event> getModelClass() { return Event.class; }
    @Override protected String getApiVersion() { return "v1"; }
}

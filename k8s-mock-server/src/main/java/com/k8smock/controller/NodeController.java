package com.k8smock.controller;
import com.k8smock.model.Node;
import com.k8smock.server.BaseClusterController;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/v1/nodes")
public class NodeController extends BaseClusterController<Node> {
    @Override protected String getKind() { return "nodes"; }
    @Override protected Class<Node> getModelClass() { return Node.class; }
    @Override protected String getApiVersion() { return "v1"; }
}

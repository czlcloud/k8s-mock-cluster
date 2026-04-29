package com.k8smock.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Node implements K8sResource {
    private String kind = "Node";
    private String apiVersion = "v1";
    private ObjectMeta metadata = new ObjectMeta();
    private NodeSpec spec = new NodeSpec();
    private NodeStatus status = new NodeStatus();

    public Node() {}

    // nested types
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class NodeSpec {
        private String role;
        private String ip;
        private Map<String, String> capacity = new HashMap<>();
        private Map<String, String> allocatable = new HashMap<>();
        private List<Taint> taints = new ArrayList<>();

        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }
        public String getIp() { return ip; }
        public void setIp(String ip) { this.ip = ip; }
        public Map<String, String> getCapacity() { return capacity; }
        public void setCapacity(Map<String, String> capacity) { this.capacity = capacity; }
        public Map<String, String> getAllocatable() { return allocatable; }
        public void setAllocatable(Map<String, String> allocatable) { this.allocatable = allocatable; }
        public List<Taint> getTaints() { return taints; }
        public void setTaints(List<Taint> taints) { this.taints = taints; }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Taint {
        private String key;
        private String value;
        private String effect;

        public Taint() {}
        public Taint(String key, String value, String effect) {
            this.key = key; this.value = value; this.effect = effect;
        }
        public String getKey() { return key; }
        public void setKey(String key) { this.key = key; }
        public String getValue() { return value; }
        public void setValue(String value) { this.value = value; }
        public String getEffect() { return effect; }
        public void setEffect(String effect) { this.effect = effect; }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class NodeCondition {
        private String type;
        private String status;
        private Instant lastHeartbeatTime;
        private Instant lastTransitionTime;
        private String reason;
        private String message;

        public NodeCondition() {}
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public Instant getLastHeartbeatTime() { return lastHeartbeatTime; }
        public void setLastHeartbeatTime(Instant t) { this.lastHeartbeatTime = t; }
        public Instant getLastTransitionTime() { return lastTransitionTime; }
        public void setLastTransitionTime(Instant t) { this.lastTransitionTime = t; }
        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class NodeAddress {
        private String type;
        private String address;
        public NodeAddress() {}
        public NodeAddress(String type, String address) { this.type = type; this.address = address; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class NodeStatus {
        private String phase = "Running";
        private List<NodeCondition> conditions = new ArrayList<>();
        private List<NodeAddress> addresses = new ArrayList<>();

        public String getPhase() { return phase; }
        public void setPhase(String phase) { this.phase = phase; }
        public List<NodeCondition> getConditions() { return conditions; }
        public void setConditions(List<NodeCondition> c) { this.conditions = c; }
        public List<NodeAddress> getAddresses() { return addresses; }
        public void setAddresses(List<NodeAddress> a) { this.addresses = a; }
    }

    // accessors
    public String getKind() { return kind; }
    public void setKind(String kind) { this.kind = kind; }
    public String getApiVersion() { return apiVersion; }
    public void setApiVersion(String v) { this.apiVersion = v; }
    public ObjectMeta getMetadata() { return metadata; }
    public void setMetadata(ObjectMeta m) { this.metadata = m; }
    public NodeSpec getSpec() { return spec; }
    public void setSpec(NodeSpec s) { this.spec = s; }
    public NodeStatus getStatus() { return status; }
    public void setStatus(NodeStatus s) { this.status = s; }
}

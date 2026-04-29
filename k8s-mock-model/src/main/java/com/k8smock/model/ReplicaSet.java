package com.k8smock.model;
import java.util.*;
public class ReplicaSet implements K8sResource {
    private String kind="ReplicaSet"; private String apiVersion="apps/v1"; private ObjectMeta metadata=new ObjectMeta(); private RSSpec spec=new RSSpec(); private RSStatus status=new RSStatus();
    public static class RSSpec { private int replicas; private Map<String,String> selector; private Deployment.PodTemplateSpec template;
        public int getReplicas(){return replicas;} public void setReplicas(int r){this.replicas=r;}
        public Map<String,String> getSelector(){return selector;} public void setSelector(Map<String,String> s){this.selector=s;}
        public Deployment.PodTemplateSpec getTemplate(){return template;} public void setTemplate(Deployment.PodTemplateSpec t){this.template=t;} }
    public static class RSStatus { private int replicas; private int readyReplicas; private int availableReplicas;
        public int getReplicas(){return replicas;} public void setReplicas(int r){this.replicas=r;}
        public int getReadyReplicas(){return readyReplicas;} public void setReadyReplicas(int r){this.readyReplicas=r;}
        public int getAvailableReplicas(){return availableReplicas;} public void setAvailableReplicas(int r){this.availableReplicas=r;} }
    public String getKind(){return kind;} public void setKind(String k){this.kind=k;}
    public String getApiVersion(){return apiVersion;} public void setApiVersion(String v){this.apiVersion=v;}
    public ObjectMeta getMetadata(){return metadata;} public void setMetadata(ObjectMeta m){this.metadata=m;}
    public RSSpec getSpec(){return spec;} public void setSpec(RSSpec s){this.spec=s;}
    public RSStatus getStatus(){return status;} public void setStatus(RSStatus s){this.status=s;}
}

package com.k8smock.model;
import java.util.*;
public class StatefulSet implements K8sResource {
    private String kind="StatefulSet"; private String apiVersion="apps/v1"; private ObjectMeta metadata=new ObjectMeta(); private STSSpec spec=new STSSpec(); private STSStatus status=new STSStatus();
    public static class STSSpec { private int replicas; private String serviceName; private Map<String,String> selector; private Deployment.PodTemplateSpec template;
        private Integer startOrdinal;
        public Integer getStartOrdinal(){return startOrdinal;} public void setStartOrdinal(Integer s){this.startOrdinal=s;}
        public int getReplicas(){return replicas;} public void setReplicas(int r){this.replicas=r;}
        public String getServiceName(){return serviceName;} public void setServiceName(String n){this.serviceName=n;}
        public Map<String,String> getSelector(){return selector;} public void setSelector(Map<String,String> s){this.selector=s;}
        public Deployment.PodTemplateSpec getTemplate(){return template;} public void setTemplate(Deployment.PodTemplateSpec t){this.template=t;} }
    public static class STSStatus { private int replicas; private int readyReplicas;
        public int getReplicas(){return replicas;} public void setReplicas(int r){this.replicas=r;}
        public int getReadyReplicas(){return readyReplicas;} public void setReadyReplicas(int r){this.readyReplicas=r;} }
    public String getKind(){return kind;} public void setKind(String k){this.kind=k;}
    public String getApiVersion(){return apiVersion;} public void setApiVersion(String v){this.apiVersion=v;}
    public ObjectMeta getMetadata(){return metadata;} public void setMetadata(ObjectMeta m){this.metadata=m;}
    public STSSpec getSpec(){return spec;} public void setSpec(STSSpec s){this.spec=s;}
    public STSStatus getStatus(){return status;} public void setStatus(STSStatus s){this.status=s;}
}

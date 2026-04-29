package com.k8smock.model;
import java.util.*;
public class DaemonSet implements K8sResource {
    private String kind="DaemonSet"; private String apiVersion="apps/v1"; private ObjectMeta metadata=new ObjectMeta(); private DSSpec spec=new DSSpec(); private DSStatus status=new DSStatus();
    public static class DSSpec { private Map<String,String> selector; private Deployment.PodTemplateSpec template;
        public Map<String,String> getSelector(){return selector;} public void setSelector(Map<String,String> s){this.selector=s;}
        public Deployment.PodTemplateSpec getTemplate(){return template;} public void setTemplate(Deployment.PodTemplateSpec t){this.template=t;} }
    public static class DSStatus { private int currentNumberScheduled; private int desiredNumberScheduled; private int numberReady;
        public int getCurrentNumberScheduled(){return currentNumberScheduled;} public void setCurrentNumberScheduled(int n){this.currentNumberScheduled=n;}
        public int getDesiredNumberScheduled(){return desiredNumberScheduled;} public void setDesiredNumberScheduled(int n){this.desiredNumberScheduled=n;}
        public int getNumberReady(){return numberReady;} public void setNumberReady(int n){this.numberReady=n;} }
    public String getKind(){return kind;} public void setKind(String k){this.kind=k;}
    public String getApiVersion(){return apiVersion;} public void setApiVersion(String v){this.apiVersion=v;}
    public ObjectMeta getMetadata(){return metadata;} public void setMetadata(ObjectMeta m){this.metadata=m;}
    public DSSpec getSpec(){return spec;} public void setSpec(DSSpec s){this.spec=s;}
    public DSStatus getStatus(){return status;} public void setStatus(DSStatus s){this.status=s;}
}

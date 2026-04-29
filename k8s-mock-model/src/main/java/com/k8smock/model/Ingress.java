package com.k8smock.model;
import java.util.*;
public class Ingress implements K8sResource {
    private String kind="Ingress"; private String apiVersion="networking.k8s.io/v1"; private ObjectMeta metadata=new ObjectMeta(); private IngressSpec spec=new IngressSpec(); private IngressStatus status=new IngressStatus();
    public static class IngressSpec { private List<Map<String,Object>> rules; private List<Map<String,Object>> tls;
        public List<Map<String,Object>> getRules(){return rules;} public void setRules(List<Map<String,Object>> r){this.rules=r;}
        public List<Map<String,Object>> getTls(){return tls;} public void setTls(List<Map<String,Object>> t){this.tls=t;} }
    public static class IngressStatus { private Map<String,Object> loadBalancer;
        public Map<String,Object> getLoadBalancer(){return loadBalancer;} public void setLoadBalancer(Map<String,Object> lb){this.loadBalancer=lb;} }
    public String getKind(){return kind;} public void setKind(String k){this.kind=k;}
    public String getApiVersion(){return apiVersion;} public void setApiVersion(String v){this.apiVersion=v;}
    public ObjectMeta getMetadata(){return metadata;} public void setMetadata(ObjectMeta m){this.metadata=m;}
    public IngressSpec getSpec(){return spec;} public void setSpec(IngressSpec s){this.spec=s;}
    public IngressStatus getStatus(){return status;} public void setStatus(IngressStatus s){this.status=s;}
}

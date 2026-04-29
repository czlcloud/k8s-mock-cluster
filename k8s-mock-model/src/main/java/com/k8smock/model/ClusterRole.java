package com.k8smock.model;
import java.util.*;
public class ClusterRole implements K8sResource {
    private String kind="ClusterRole"; private String apiVersion="rbac.authorization.k8s.io/v1"; private ObjectMeta metadata=new ObjectMeta(); private List<Map<String,Object>> rules;
    public String getKind(){return kind;} public void setKind(String k){this.kind=k;}
    public String getApiVersion(){return apiVersion;} public void setApiVersion(String v){this.apiVersion=v;}
    public ObjectMeta getMetadata(){return metadata;} public void setMetadata(ObjectMeta m){this.metadata=m;}
    public List<Map<String,Object>> getRules(){return rules;} public void setRules(List<Map<String,Object>> r){this.rules=r;}
}

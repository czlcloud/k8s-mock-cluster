package com.k8smock.model;
import java.util.*;
public class ResourceQuota implements K8sResource {
    private String kind="ResourceQuota"; private String apiVersion="v1"; private ObjectMeta metadata=new ObjectMeta(); private QuotaSpec spec=new QuotaSpec(); private QuotaStatus status=new QuotaStatus();
    public static class QuotaSpec { private Map<String,String> hard; public Map<String,String> getHard(){return hard;} public void setHard(Map<String,String> h){this.hard=h;} }
    public static class QuotaStatus { private Map<String,String> used; public Map<String,String> getUsed(){return used;} public void setUsed(Map<String,String> u){this.used=u;} }
    public String getKind(){return kind;} public void setKind(String k){this.kind=k;}
    public String getApiVersion(){return apiVersion;} public void setApiVersion(String v){this.apiVersion=v;}
    public ObjectMeta getMetadata(){return metadata;} public void setMetadata(ObjectMeta m){this.metadata=m;}
    public QuotaSpec getSpec(){return spec;} public void setSpec(QuotaSpec s){this.spec=s;}
    public QuotaStatus getStatus(){return status;} public void setStatus(QuotaStatus s){this.status=s;}
}

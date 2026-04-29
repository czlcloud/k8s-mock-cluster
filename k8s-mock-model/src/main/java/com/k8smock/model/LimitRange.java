package com.k8smock.model;
import java.util.*;
public class LimitRange implements K8sResource {
    private String kind="LimitRange"; private String apiVersion="v1"; private ObjectMeta metadata=new ObjectMeta(); private LimitRangeSpec spec=new LimitRangeSpec();
    public static class LimitRangeSpec { private List<Map<String,Object>> limits; public List<Map<String,Object>> getLimits(){return limits;} public void setLimits(List<Map<String,Object>> l){this.limits=l;} }
    public String getKind(){return kind;} public void setKind(String k){this.kind=k;}
    public String getApiVersion(){return apiVersion;} public void setApiVersion(String v){this.apiVersion=v;}
    public ObjectMeta getMetadata(){return metadata;} public void setMetadata(ObjectMeta m){this.metadata=m;}
    public LimitRangeSpec getSpec(){return spec;} public void setSpec(LimitRangeSpec s){this.spec=s;}
}

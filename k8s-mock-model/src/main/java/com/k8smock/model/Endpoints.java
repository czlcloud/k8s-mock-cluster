package com.k8smock.model;
import java.util.*;
public class Endpoints implements K8sResource {
    private String kind="Endpoints"; private String apiVersion="v1"; private ObjectMeta metadata=new ObjectMeta(); private List<Map<String,Object>> subsets;
    public String getKind(){return kind;} public void setKind(String k){this.kind=k;}
    public String getApiVersion(){return apiVersion;} public void setApiVersion(String v){this.apiVersion=v;}
    public ObjectMeta getMetadata(){return metadata;} public void setMetadata(ObjectMeta m){this.metadata=m;}
    public List<Map<String,Object>> getSubsets(){return subsets;} public void setSubsets(List<Map<String,Object>> s){this.subsets=s;}
}

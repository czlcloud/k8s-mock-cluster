package com.k8smock.model;
import java.util.*;
public class ServiceAccount implements K8sResource {
    private String kind="ServiceAccount"; private String apiVersion="v1"; private ObjectMeta metadata=new ObjectMeta();
    private List<Map<String,String>> secrets; private List<Map<String,String>> imagePullSecrets;
    public String getKind(){return kind;} public void setKind(String k){this.kind=k;}
    public String getApiVersion(){return apiVersion;} public void setApiVersion(String v){this.apiVersion=v;}
    public ObjectMeta getMetadata(){return metadata;} public void setMetadata(ObjectMeta m){this.metadata=m;}
    public List<Map<String,String>> getSecrets(){return secrets;} public void setSecrets(List<Map<String,String>> s){this.secrets=s;}
    public List<Map<String,String>> getImagePullSecrets(){return imagePullSecrets;} public void setImagePullSecrets(List<Map<String,String>> s){this.imagePullSecrets=s;}
}

package com.k8smock.model;
import java.util.*;
public class StorageClass implements K8sResource {
    private String kind="StorageClass"; private String apiVersion="storage.k8s.io/v1"; private ObjectMeta metadata=new ObjectMeta();
    private String provisioner; private Map<String,String> parameters; private String reclaimPolicy; private String volumeBindingMode;
    public String getKind(){return kind;} public void setKind(String k){this.kind=k;}
    public String getApiVersion(){return apiVersion;} public void setApiVersion(String v){this.apiVersion=v;}
    public ObjectMeta getMetadata(){return metadata;} public void setMetadata(ObjectMeta m){this.metadata=m;}
    public String getProvisioner(){return provisioner;} public void setProvisioner(String p){this.provisioner=p;}
    public Map<String,String> getParameters(){return parameters;} public void setParameters(Map<String,String> p){this.parameters=p;}
    public String getReclaimPolicy(){return reclaimPolicy;} public void setReclaimPolicy(String r){this.reclaimPolicy=r;}
    public String getVolumeBindingMode(){return volumeBindingMode;} public void setVolumeBindingMode(String m){this.volumeBindingMode=m;}
}

package com.k8smock.model;
import java.util.Map;
public class VolumeAttributesClass implements K8sResource {
    private String kind="VolumeAttributesClass"; private String apiVersion="storage.k8s.io/v1alpha1"; private ObjectMeta metadata=new ObjectMeta();
    private String driverName; private Map<String,String> parameters;
    public String getKind(){return kind;} public void setKind(String k){this.kind=k;}
    public String getApiVersion(){return apiVersion;} public void setApiVersion(String v){this.apiVersion=v;}
    public ObjectMeta getMetadata(){return metadata;} public void setMetadata(ObjectMeta m){this.metadata=m;}
    public String getDriverName(){return driverName;} public void setDriverName(String d){this.driverName=d;}
    public Map<String,String> getParameters(){return parameters;} public void setParameters(Map<String,String> p){this.parameters=p;}
}

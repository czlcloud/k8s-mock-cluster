package com.k8smock.model;
import java.util.Map;
public class IPAddress implements K8sResource {
    private String kind="IPAddress"; private String apiVersion="networking.k8s.io/v1alpha1"; private ObjectMeta metadata=new ObjectMeta();
    private IPASpec spec=new IPASpec();
    public static class IPASpec { private Map<String,String> parentRef; public Map<String,String> getParentRef(){return parentRef;} public void setParentRef(Map<String,String> p){this.parentRef=p;} }
    public String getKind(){return kind;} public void setKind(String k){this.kind=k;}
    public String getApiVersion(){return apiVersion;} public void setApiVersion(String v){this.apiVersion=v;}
    public ObjectMeta getMetadata(){return metadata;} public void setMetadata(ObjectMeta m){this.metadata=m;}
    public IPASpec getSpec(){return spec;} public void setSpec(IPASpec s){this.spec=s;}
}

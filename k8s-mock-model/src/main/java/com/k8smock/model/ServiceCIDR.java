package com.k8smock.model;
import java.util.Map;
import java.util.List;
public class ServiceCIDR implements K8sResource {
    private String kind="ServiceCIDR"; private String apiVersion="networking.k8s.io/v1alpha1"; private ObjectMeta metadata=new ObjectMeta();
    private SCIDRSpec spec=new SCIDRSpec(); private SCIDRStatus status=new SCIDRStatus();
    public static class SCIDRSpec { private List<String> cidrs; public List<String> getCidrs(){return cidrs;} public void setCidrs(List<String> c){this.cidrs=c;} }
    public static class SCIDRStatus { private List<Map<String,String>> conditions; public List<Map<String,String>> getConditions(){return conditions;} public void setConditions(List<Map<String,String>> c){this.conditions=c;} }
    public String getKind(){return kind;} public void setKind(String k){this.kind=k;}
    public String getApiVersion(){return apiVersion;} public void setApiVersion(String v){this.apiVersion=v;}
    public ObjectMeta getMetadata(){return metadata;} public void setMetadata(ObjectMeta m){this.metadata=m;}
    public SCIDRSpec getSpec(){return spec;} public void setSpec(SCIDRSpec s){this.spec=s;}
    public SCIDRStatus getStatus(){return status;} public void setStatus(SCIDRStatus s){this.status=s;}
}

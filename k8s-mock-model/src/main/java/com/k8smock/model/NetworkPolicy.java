package com.k8smock.model;
import java.util.*;
public class NetworkPolicy implements K8sResource {
    private String kind="NetworkPolicy"; private String apiVersion="networking.k8s.io/v1"; private ObjectMeta metadata=new ObjectMeta(); private NPSpec spec=new NPSpec();
    public static class NPSpec { private Map<String,String> podSelector; private List<String> policyTypes; private List<Map<String,Object>> ingress; private List<Map<String,Object>> egress;
        public Map<String,String> getPodSelector(){return podSelector;} public void setPodSelector(Map<String,String> s){this.podSelector=s;}
        public List<String> getPolicyTypes(){return policyTypes;} public void setPolicyTypes(List<String> t){this.policyTypes=t;}
        public List<Map<String,Object>> getIngress(){return ingress;} public void setIngress(List<Map<String,Object>> i){this.ingress=i;}
        public List<Map<String,Object>> getEgress(){return egress;} public void setEgress(List<Map<String,Object>> e){this.egress=e;} }
    public String getKind(){return kind;} public void setKind(String k){this.kind=k;}
    public String getApiVersion(){return apiVersion;} public void setApiVersion(String v){this.apiVersion=v;}
    public ObjectMeta getMetadata(){return metadata;} public void setMetadata(ObjectMeta m){this.metadata=m;}
    public NPSpec getSpec(){return spec;} public void setSpec(NPSpec s){this.spec=s;}
}

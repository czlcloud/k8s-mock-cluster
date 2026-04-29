package com.k8smock.model;
import java.util.*;
public class ClusterRoleBinding implements K8sResource {
    private String kind="ClusterRoleBinding"; private String apiVersion="rbac.authorization.k8s.io/v1"; private ObjectMeta metadata=new ObjectMeta(); private List<Map<String,Object>> subjects; private Map<String,String> roleRef;
    public String getKind(){return kind;} public void setKind(String k){this.kind=k;}
    public String getApiVersion(){return apiVersion;} public void setApiVersion(String v){this.apiVersion=v;}
    public ObjectMeta getMetadata(){return metadata;} public void setMetadata(ObjectMeta m){this.metadata=m;}
    public List<Map<String,Object>> getSubjects(){return subjects;} public void setSubjects(List<Map<String,Object>> s){this.subjects=s;}
    public Map<String,String> getRoleRef(){return roleRef;} public void setRoleRef(Map<String,String> r){this.roleRef=r;}
}

package com.k8smock.model;
import java.util.*;
public class PersistentVolumeClaim implements K8sResource {
    private String kind = "PersistentVolumeClaim"; private String apiVersion = "v1";
    private ObjectMeta metadata = new ObjectMeta(); private PVCSpec spec = new PVCSpec(); private PVCStatus status = new PVCStatus();
    public static class PVCSpec {
        private List<String> accessModes; private Map<String,String> resources; private String volumeName;
        public List<String> getAccessModes(){return accessModes;} public void setAccessModes(List<String> a){this.accessModes=a;}
        public Map<String,String> getResources(){return resources;} public void setResources(Map<String,String> r){this.resources=r;}
        public String getVolumeName(){return volumeName;} public void setVolumeName(String v){this.volumeName=v;}
    }
    public static class PVCStatus { private String phase; public String getPhase(){return phase;} public void setPhase(String p){this.phase=p;} }
    public String getKind(){return kind;} public void setKind(String k){this.kind=k;}
    public String getApiVersion(){return apiVersion;} public void setApiVersion(String v){this.apiVersion=v;}
    public ObjectMeta getMetadata(){return metadata;} public void setMetadata(ObjectMeta m){this.metadata=m;}
    public PVCSpec getSpec(){return spec;} public void setSpec(PVCSpec s){this.spec=s;}
    public PVCStatus getStatus(){return status;} public void setStatus(PVCStatus s){this.status=s;}
}

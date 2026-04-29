package com.k8smock.model;
import java.util.*;
public class PersistentVolume implements K8sResource {
    private String kind = "PersistentVolume"; private String apiVersion = "v1";
    private ObjectMeta metadata = new ObjectMeta(); private PVSpec spec = new PVSpec(); private PVStatus status = new PVStatus();
    public static class PVSpec {
        private Map<String, String> capacity = new HashMap<>(); private List<String> accessModes; private String persistentVolumeReclaimPolicy;
        public Map<String,String> getCapacity(){return capacity;} public void setCapacity(Map<String,String> c){this.capacity=c;}
        public List<String> getAccessModes(){return accessModes;} public void setAccessModes(List<String> a){this.accessModes=a;}
        public String getPersistentVolumeReclaimPolicy(){return persistentVolumeReclaimPolicy;} public void setPersistentVolumeReclaimPolicy(String p){this.persistentVolumeReclaimPolicy=p;}
    }
    public static class PVStatus { private String phase; public String getPhase(){return phase;} public void setPhase(String p){this.phase=p;} }
    public String getKind(){return kind;} public void setKind(String k){this.kind=k;}
    public String getApiVersion(){return apiVersion;} public void setApiVersion(String v){this.apiVersion=v;}
    public ObjectMeta getMetadata(){return metadata;} public void setMetadata(ObjectMeta m){this.metadata=m;}
    public PVSpec getSpec(){return spec;} public void setSpec(PVSpec s){this.spec=s;}
    public PVStatus getStatus(){return status;} public void setStatus(PVStatus s){this.status=s;}
}

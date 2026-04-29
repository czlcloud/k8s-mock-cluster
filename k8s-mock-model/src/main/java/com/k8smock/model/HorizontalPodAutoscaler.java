package com.k8smock.model;
import java.util.Map;
public class HorizontalPodAutoscaler implements K8sResource {
    private String kind="HorizontalPodAutoscaler"; private String apiVersion="autoscaling/v1"; private ObjectMeta metadata=new ObjectMeta(); private HPASpec spec=new HPASpec(); private HPAStatus status=new HPAStatus();
    public static class HPASpec { private Map<String,String> scaleTargetRef; private int minReplicas; private int maxReplicas;
        public Map<String,String> getScaleTargetRef(){return scaleTargetRef;} public void setScaleTargetRef(Map<String,String> r){this.scaleTargetRef=r;}
        public int getMinReplicas(){return minReplicas;} public void setMinReplicas(int r){this.minReplicas=r;}
        public int getMaxReplicas(){return maxReplicas;} public void setMaxReplicas(int r){this.maxReplicas=r;} }
    public static class HPAStatus { private int currentReplicas; private int desiredReplicas;
        public int getCurrentReplicas(){return currentReplicas;} public void setCurrentReplicas(int r){this.currentReplicas=r;}
        public int getDesiredReplicas(){return desiredReplicas;} public void setDesiredReplicas(int r){this.desiredReplicas=r;} }
    public String getKind(){return kind;} public void setKind(String k){this.kind=k;}
    public String getApiVersion(){return apiVersion;} public void setApiVersion(String v){this.apiVersion=v;}
    public ObjectMeta getMetadata(){return metadata;} public void setMetadata(ObjectMeta m){this.metadata=m;}
    public HPASpec getSpec(){return spec;} public void setSpec(HPASpec s){this.spec=s;}
    public HPAStatus getStatus(){return status;} public void setStatus(HPAStatus s){this.status=s;}
}

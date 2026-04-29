package com.k8smock.model;
import java.time.Instant;
public class Event implements K8sResource {
    private String kind = "Event"; private String apiVersion = "v1";
    private ObjectMeta metadata = new ObjectMeta(); private String type; private String reason; private String message;
    private int count; private Instant firstTimestamp; private Instant lastTimestamp;
    public String getKind(){return kind;} public void setKind(String k){this.kind=k;}
    public String getApiVersion(){return apiVersion;} public void setApiVersion(String v){this.apiVersion=v;}
    public ObjectMeta getMetadata(){return metadata;} public void setMetadata(ObjectMeta m){this.metadata=m;}
    public String getType(){return type;} public void setType(String t){this.type=t;}
    public String getReason(){return reason;} public void setReason(String r){this.reason=r;}
    public String getMessage(){return message;} public void setMessage(String m){this.message=m;}
    public int getCount(){return count;} public void setCount(int c){this.count=c;}
    public Instant getFirstTimestamp(){return firstTimestamp;} public void setFirstTimestamp(Instant t){this.firstTimestamp=t;}
    public Instant getLastTimestamp(){return lastTimestamp;} public void setLastTimestamp(Instant t){this.lastTimestamp=t;}
}

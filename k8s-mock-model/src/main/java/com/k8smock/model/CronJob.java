package com.k8smock.model;
public class CronJob implements K8sResource {
    private String kind="CronJob"; private String apiVersion="batch/v1"; private ObjectMeta metadata=new ObjectMeta(); private CronJobSpec spec=new CronJobSpec(); private CronJobStatus status=new CronJobStatus();
    public static class CronJobSpec { private String schedule; private Job.JobSpec jobTemplate;
        public String getSchedule(){return schedule;} public void setSchedule(String s){this.schedule=s;}
        public Job.JobSpec getJobTemplate(){return jobTemplate;} public void setJobTemplate(Job.JobSpec t){this.jobTemplate=t;} }
    public static class CronJobStatus { private String lastScheduleTime;
        public String getLastScheduleTime(){return lastScheduleTime;} public void setLastScheduleTime(String t){this.lastScheduleTime=t;} }
    public String getKind(){return kind;} public void setKind(String k){this.kind=k;}
    public String getApiVersion(){return apiVersion;} public void setApiVersion(String v){this.apiVersion=v;}
    public ObjectMeta getMetadata(){return metadata;} public void setMetadata(ObjectMeta m){this.metadata=m;}
    public CronJobSpec getSpec(){return spec;} public void setSpec(CronJobSpec s){this.spec=s;}
    public CronJobStatus getStatus(){return status;} public void setStatus(CronJobStatus s){this.status=s;}
}

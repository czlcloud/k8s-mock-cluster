package com.k8smock.model;
public class Job implements K8sResource {
    private String kind="Job"; private String apiVersion="batch/v1"; private ObjectMeta metadata=new ObjectMeta(); private JobSpec spec=new JobSpec(); private JobStatus status=new JobStatus();
    public static class JobSpec { private int parallelism=1; private int completions=1; private Deployment.PodTemplateSpec template;
        public int getParallelism(){return parallelism;} public void setParallelism(int p){this.parallelism=p;}
        public int getCompletions(){return completions;} public void setCompletions(int c){this.completions=c;}
        public Deployment.PodTemplateSpec getTemplate(){return template;} public void setTemplate(Deployment.PodTemplateSpec t){this.template=t;} }
    public static class JobStatus { private int succeeded; private int failed; private String completionTime;
        private String podReplacementPolicy;
        private String managedBy;
        public String getPodReplacementPolicy(){return podReplacementPolicy;} public void setPodReplacementPolicy(String p){this.podReplacementPolicy=p;}
        public String getManagedBy(){return managedBy;} public void setManagedBy(String m){this.managedBy=m;}
        public int getSucceeded(){return succeeded;} public void setSucceeded(int s){this.succeeded=s;}
        public int getFailed(){return failed;} public void setFailed(int f){this.failed=f;}
        public String getCompletionTime(){return completionTime;} public void setCompletionTime(String t){this.completionTime=t;} }
    public String getKind(){return kind;} public void setKind(String k){this.kind=k;}
    public String getApiVersion(){return apiVersion;} public void setApiVersion(String v){this.apiVersion=v;}
    public ObjectMeta getMetadata(){return metadata;} public void setMetadata(ObjectMeta m){this.metadata=m;}
    public JobSpec getSpec(){return spec;} public void setSpec(JobSpec s){this.spec=s;}
    public JobStatus getStatus(){return status;} public void setStatus(JobStatus s){this.status=s;}
}

package com.alibaba.hologres.ray.k8s.config;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

public class RayClusterConfig {

    // Global configuration
    private String clusterName;
    private String namespace = "datasource";
    private String rayVersion = "2.46.0";
    private String imageRepository = "registry.cn-beijing.aliyuncs.com/rayproject/ray";
    private String imageTag = "2.46.0.0e19ea";
    private String imagePullPolicy = "IfNotPresent";

    // Head configuration
    private String headCpuRequest = "1";
    private String headCpuLimit = "1";
    private String headMemoryRequest = "4G";
    private String headMemoryLimit = "4G";
    private int headReplicas = 1;

    // Worker configuration
    private String workerGroupName = "workergroup";
    private int workerReplicas = 1;
    private int workerMinReplicas = 1;
    private int workerMaxReplicas = 3;
    private String workerCpuRequest = "1";
    private String workerCpuLimit = "1";
    private String workerMemoryRequest = "3G";
    private String workerMemoryLimit = "3G";

    // Advanced configuration
    private Map<String, String> containerEnv = new HashMap<>();
    private Map<String, String> rayStartParams = new HashMap<>();
    private Map<String, String> nodeSelector = new HashMap<>();
    private List<Map<String, Object>> tolerations = new LinkedList<>();
    private Map<String, Object> affinity = new HashMap<>();
    private boolean enableAutoscaler = true;

    public RayClusterConfig() {}

    public RayClusterConfig(String clusterName) {
        this.clusterName = clusterName;
    }

    // Getters and Setters

    public String getClusterName() {
        return clusterName;
    }

    public void setClusterName(String clusterName) {
        this.clusterName = clusterName;
    }

    public String getNamespace() {
        return namespace;
    }

    public void setNamespace(String namespace) {
        this.namespace = namespace;
    }

    public String getRayVersion() {
        return rayVersion;
    }

    public void setRayVersion(String rayVersion) {
        this.rayVersion = rayVersion;
    }

    public String getImageRepository() {
        return imageRepository;
    }

    public void setImageRepository(String imageRepository) {
        this.imageRepository = imageRepository;
    }

    public String getImageTag() {
        return imageTag;
    }

    public void setImageTag(String imageTag) {
        this.imageTag = imageTag;
    }

    public String getImagePullPolicy() {
        return imagePullPolicy;
    }

    public void setImagePullPolicy(String imagePullPolicy) {
        this.imagePullPolicy = imagePullPolicy;
    }

    public String getHeadCpuRequest() {
        return headCpuRequest;
    }

    public void setHeadCpuRequest(String headCpuRequest) {
        this.headCpuRequest = headCpuRequest;
    }

    public String getHeadCpuLimit() {
        return headCpuLimit;
    }

    public void setHeadCpuLimit(String headCpuLimit) {
        this.headCpuLimit = headCpuLimit;
    }

    public String getHeadMemoryRequest() {
        return headMemoryRequest;
    }

    public void setHeadMemoryRequest(String headMemoryRequest) {
        this.headMemoryRequest = headMemoryRequest;
    }

    public String getHeadMemoryLimit() {
        return headMemoryLimit;
    }

    public void setHeadMemoryLimit(String headMemoryLimit) {
        this.headMemoryLimit = headMemoryLimit;
    }

    public int getHeadReplicas() {
        return headReplicas;
    }

    public void setHeadReplicas(int headReplicas) {
        this.headReplicas = headReplicas;
    }

    public String getWorkerGroupName() {
        return workerGroupName;
    }

    public void setWorkerGroupName(String workerGroupName) {
        this.workerGroupName = workerGroupName;
    }

    public int getWorkerReplicas() {
        return workerReplicas;
    }

    public void setWorkerReplicas(int workerReplicas) {
        this.workerReplicas = workerReplicas;
    }

    public int getWorkerMinReplicas() {
        return workerMinReplicas;
    }

    public void setWorkerMinReplicas(int workerMinReplicas) {
        this.workerMinReplicas = workerMinReplicas;
    }

    public int getWorkerMaxReplicas() {
        return workerMaxReplicas;
    }

    public void setWorkerMaxReplicas(int workerMaxReplicas) {
        this.workerMaxReplicas = workerMaxReplicas;
    }

    public String getWorkerCpuRequest() {
        return workerCpuRequest;
    }

    public void setWorkerCpuRequest(String workerCpuRequest) {
        this.workerCpuRequest = workerCpuRequest;
    }

    public String getWorkerCpuLimit() {
        return workerCpuLimit;
    }

    public void setWorkerCpuLimit(String workerCpuLimit) {
        this.workerCpuLimit = workerCpuLimit;
    }

    public String getWorkerMemoryRequest() {
        return workerMemoryRequest;
    }

    public void setWorkerMemoryRequest(String workerMemoryRequest) {
        this.workerMemoryRequest = workerMemoryRequest;
    }

    public String getWorkerMemoryLimit() {
        return workerMemoryLimit;
    }

    public void setWorkerMemoryLimit(String workerMemoryLimit) {
        this.workerMemoryLimit = workerMemoryLimit;
    }

    public Map<String, String> getContainerEnv() {
        return containerEnv;
    }

    public void setContainerEnv(Map<String, String> containerEnv) {
        this.containerEnv = containerEnv;
    }

    public Map<String, String> getRayStartParams() {
        return rayStartParams;
    }

    public void setRayStartParams(Map<String, String> rayStartParams) {
        this.rayStartParams = rayStartParams;
    }

    public Map<String, String> getNodeSelector() {
        return nodeSelector;
    }

    public void setNodeSelector(Map<String, String> nodeSelector) {
        this.nodeSelector = nodeSelector;
    }

    public List<Map<String, Object>> getTolerations() {
        return tolerations;
    }

    public void setTolerations(List<Map<String, Object>> tolerations) {
        this.tolerations = tolerations;
    }

    public Map<String, Object> getAffinity() {
        return affinity;
    }

    public void setAffinity(Map<String, Object> affinity) {
        this.affinity = affinity;
    }

    public boolean isEnableAutoscaler() {
        return enableAutoscaler;
    }

    public void setEnableAutoscaler(boolean enableAutoscaler) {
        this.enableAutoscaler = enableAutoscaler;
    }

    @Override
    public String toString() {
        return "RayClusterConfig{"
                + "clusterName='"
                + clusterName
                + '\''
                + ", namespace='"
                + namespace
                + '\''
                + ", rayVersion='"
                + rayVersion
                + '\''
                + ", imageRepository='"
                + imageRepository
                + '\''
                + ", imageTag='"
                + imageTag
                + '\''
                + ", imagePullPolicy='"
                + imagePullPolicy
                + '\''
                + ", headCpuRequest='"
                + headCpuRequest
                + '\''
                + ", headCpuLimit='"
                + headCpuLimit
                + '\''
                + ", headMemoryRequest='"
                + headMemoryRequest
                + '\''
                + ", headMemoryLimit='"
                + headMemoryLimit
                + '\''
                + ", headReplicas="
                + headReplicas
                + ", workerGroupName='"
                + workerGroupName
                + '\''
                + ", workerReplicas="
                + workerReplicas
                + ", workerMinReplicas="
                + workerMinReplicas
                + ", workerMaxReplicas="
                + workerMaxReplicas
                + ", workerCpuRequest='"
                + workerCpuRequest
                + '\''
                + ", workerCpuLimit='"
                + workerCpuLimit
                + '\''
                + ", workerMemoryRequest='"
                + workerMemoryRequest
                + '\''
                + ", workerMemoryLimit='"
                + workerMemoryLimit
                + '\''
                + ", enableAutoscaler="
                + enableAutoscaler
                + '}';
    }
}

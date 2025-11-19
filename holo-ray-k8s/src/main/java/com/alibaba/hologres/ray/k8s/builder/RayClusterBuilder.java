package com.alibaba.hologres.ray.k8s.builder;

import com.alibaba.hologres.ray.k8s.config.RayClusterConfig;

import java.util.List;
import java.util.Map;

public class RayClusterBuilder {

    private final RayClusterConfig config;

    public RayClusterBuilder() {
        this.config = new RayClusterConfig();
    }

    public RayClusterBuilder withClusterName(String clusterName) {
        config.setClusterName(clusterName);
        return this;
    }

    public RayClusterBuilder withNamespace(String namespace) {
        config.setNamespace(namespace);
        return this;
    }

    public RayClusterBuilder withRayVersion(String rayVersion) {
        config.setRayVersion(rayVersion);
        return this;
    }

    public RayClusterBuilder withImageRepository(String imageRepository) {
        config.setImageRepository(imageRepository);
        return this;
    }

    public RayClusterBuilder withImageTag(String imageTag) {
        config.setImageTag(imageTag);
        return this;
    }

    public RayClusterBuilder withImagePullPolicy(String imagePullPolicy) {
        config.setImagePullPolicy(imagePullPolicy);
        return this;
    }

    public RayClusterBuilder withHeadCpuRequest(String cpuRequest) {
        config.setHeadCpuRequest(cpuRequest);
        return this;
    }

    public RayClusterBuilder withHeadCpuLimit(String cpuLimit) {
        config.setHeadCpuLimit(cpuLimit);
        return this;
    }

    public RayClusterBuilder withHeadMemory(String memory) {
        config.setHeadMemoryRequest(memory);
        config.setHeadMemoryLimit(memory);
        return this;
    }

    public RayClusterBuilder withHeadMemoryRequest(String memoryRequest) {
        config.setHeadMemoryRequest(memoryRequest);
        return this;
    }

    public RayClusterBuilder withHeadMemoryLimit(String memoryLimit) {
        config.setHeadMemoryLimit(memoryLimit);
        return this;
    }

    public RayClusterBuilder withHeadCpu(String cpu) {
        config.setHeadCpuRequest(cpu);
        config.setHeadCpuLimit(cpu);
        return this;
    }

    public RayClusterBuilder withWorkerGroupName(String workerGroupName) {
        config.setWorkerGroupName(workerGroupName);
        return this;
    }

    public RayClusterBuilder withWorkerReplicas(int replicas) {
        config.setWorkerReplicas(replicas);
        return this;
    }

    public RayClusterBuilder withWorkerMinReplicas(int minReplicas) {
        config.setWorkerMinReplicas(minReplicas);
        return this;
    }

    public RayClusterBuilder withWorkerMaxReplicas(int maxReplicas) {
        config.setWorkerMaxReplicas(maxReplicas);
        return this;
    }

    public RayClusterBuilder withWorkerCpuRequest(String cpuRequest) {
        config.setWorkerCpuRequest(cpuRequest);
        return this;
    }

    public RayClusterBuilder withWorkerCpuLimit(String cpuLimit) {
        config.setWorkerCpuLimit(cpuLimit);
        return this;
    }

    public RayClusterBuilder withWorkerMemory(String memory) {
        config.setWorkerMemoryRequest(memory);
        config.setWorkerMemoryLimit(memory);
        return this;
    }

    public RayClusterBuilder withWorkerMemoryRequest(String memoryRequest) {
        config.setWorkerMemoryRequest(memoryRequest);
        return this;
    }

    public RayClusterBuilder withWorkerMemoryLimit(String memoryLimit) {
        config.setWorkerMemoryLimit(memoryLimit);
        return this;
    }

    public RayClusterBuilder withWorkerCpu(String cpu) {
        config.setWorkerCpuRequest(cpu);
        config.setWorkerCpuLimit(cpu);
        return this;
    }

    public RayClusterBuilder withContainerEnv(String key, String value) {
        config.getContainerEnv().put(key, value);
        return this;
    }

    public RayClusterBuilder withContainerEnv(Map<String, String> env) {
        config.getContainerEnv().putAll(env);
        return this;
    }

    public RayClusterBuilder withRayStartParams(String key, String value) {
        config.getRayStartParams().put(key, value);
        return this;
    }

    public RayClusterBuilder withRayStartParams(Map<String, String> params) {
        config.getRayStartParams().putAll(params);
        return this;
    }

    public RayClusterBuilder withNodeSelector(String key, String value) {
        config.getNodeSelector().put(key, value);
        return this;
    }

    public RayClusterBuilder withNodeSelector(Map<String, String> nodeSelector) {
        config.getNodeSelector().putAll(nodeSelector);
        return this;
    }

    public RayClusterBuilder withToleration(Map<String, Object> toleration) {
        config.getTolerations().add(toleration);
        return this;
    }

    public RayClusterBuilder withTolerations(List<Map<String, Object>> tolerations) {
        config.getTolerations().addAll(tolerations);
        return this;
    }

    public RayClusterBuilder withAffinity(Map<String, Object> affinity) {
        config.getAffinity().putAll(affinity);
        return this;
    }

    public RayClusterBuilder withEnableAutoscaler(boolean enableAutoscaler) {
        config.setEnableAutoscaler(enableAutoscaler);
        return this;
    }

    public RayClusterConfig build() {
        validateConfig();
        return config;
    }

    private void validateConfig() {
        if (config.getClusterName() == null || config.getClusterName().trim().isEmpty()) {
            throw new IllegalArgumentException("Cluster name must not be null or empty");
        }

        if (config.getWorkerReplicas() < config.getWorkerMinReplicas()) {
            throw new IllegalArgumentException("Worker replicas must be >= worker min replicas");
        }

        if (config.getWorkerReplicas() > config.getWorkerMaxReplicas()) {
            throw new IllegalArgumentException("Worker replicas must be <= worker max replicas");
        }

        if (config.getWorkerMinReplicas() > config.getWorkerMaxReplicas()) {
            throw new IllegalArgumentException(
                    "Worker min replicas must be <= worker max replicas");
        }
    }
}

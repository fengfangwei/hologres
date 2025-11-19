package com.alibaba.hologres.ray.k8s.example;

import io.kubernetes.client.openapi.ApiClient;
import io.kubernetes.client.openapi.ApiException;

import com.alibaba.hologres.ray.k8s.builder.RayClusterBuilder;
import com.alibaba.hologres.ray.k8s.config.RayClusterConfig;
import com.alibaba.hologres.ray.k8s.creator.RayClusterCreator;
import com.alibaba.hologres.ray.k8s.model.K8sClientUtil;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class RayClusterExample {

    private static final Logger logger = LoggerFactory.getLogger(RayClusterExample.class);

    public static void main(String[] args) throws IOException, ApiException, InterruptedException {
        logger.info("Starting RayCluster configuration example");

        basicExample();
        advancedExample();
    }

    private static void basicExample() throws IOException {
        logger.info("=== Basic RayCluster Configuration Example ===");

        RayClusterConfig config =
                new RayClusterBuilder()
                        .withClusterName("my-ray-cluster")
                        .withNamespace("datasource")
                        .withHeadCpuRequest("1")
                        .withHeadMemory("4G")
                        .withWorkerReplicas(1)
                        .withWorkerMemory("3G")
                        .build();

        logger.info("Basic Configuration created: {}", config);

        RayClusterCreator creator = new RayClusterCreator();
        String yaml = creator.getRayClusterYaml(config);
        logger.info("Generated YAML:\n{}", yaml);
    }

    private static void advancedExample() throws IOException {
        logger.info("=== Advanced RayCluster Configuration Example ===");

        Map<String, String> env = new HashMap<>();
        env.put("RAY_memory", "2000000000");
        env.put("RAY_object_store_memory", "1000000000");

        Map<String, String> rayStartParams = new HashMap<>();
        rayStartParams.put("--memory", "2000000000");
        rayStartParams.put("--object-store-memory", "1000000000");

        Map<String, String> nodeSelector = new HashMap<>();
        nodeSelector.put("ray-node-type", "compute");

        RayClusterConfig config =
                new RayClusterBuilder()
                        .withClusterName("advanced-ray-cluster")
                        .withNamespace("production")
                        .withRayVersion("2.46.0")
                        .withImageRepository("registry.cn-beijing.aliyuncs.com/rayproject/ray")
                        .withImageTag("2.46.0.0e19ea")
                        .withImagePullPolicy("IfNotPresent")
                        .withHeadCpuRequest("2")
                        .withHeadCpuLimit("4")
                        .withHeadMemoryRequest("8G")
                        .withHeadMemoryLimit("8G")
                        .withWorkerGroupName("compute-workers")
                        .withWorkerReplicas(3)
                        .withWorkerMinReplicas(1)
                        .withWorkerMaxReplicas(10)
                        .withWorkerCpuRequest("2")
                        .withWorkerCpuLimit("2")
                        .withWorkerMemoryRequest("4G")
                        .withWorkerMemoryLimit("4G")
                        .withContainerEnv(env)
                        .withRayStartParams(rayStartParams)
                        .withNodeSelector(nodeSelector)
                        .withEnableAutoscaler(true)
                        .build();

        logger.info("Advanced Configuration created: {}", config);

        RayClusterCreator creator = new RayClusterCreator();
        String yaml = creator.getRayClusterYaml(config);
        logger.info("Generated YAML:\n{}", yaml);
    }

    public static void deployRayClusterExample()
            throws IOException, ApiException, InterruptedException {
        logger.info("=== Deploying RayCluster Example ===");

        try {
            ApiClient apiClient = K8sClientUtil.getK8sConfig();

            RayClusterConfig config =
                    new RayClusterBuilder()
                            .withClusterName("deployment-ray-cluster")
                            .withNamespace("datasource")
                            .withHeadCpu("2")
                            .withHeadMemory("8G")
                            .withWorkerReplicas(2)
                            .withWorkerCpu("1")
                            .withWorkerMemory("4G")
                            .withEnableAutoscaler(true)
                            .build();

            RayClusterCreator creator = new RayClusterCreator();

            creator.createRayCluster(apiClient, config);
            logger.info("RayCluster created successfully");

            creator.waitForClusterReady(
                    apiClient, config.getClusterName(), config.getNamespace(), 300);
            logger.info("RayCluster is ready");

            Map<String, Object> status =
                    creator.getRayClusterStatus(
                            apiClient, config.getClusterName(), config.getNamespace());
            logger.info("Cluster status: {}", status);

        } catch (IOException e) {
            logger.error("Failed to load Kubernetes configuration", e);
        }
    }

    public static void updateRayClusterExample() throws IOException, ApiException {
        logger.info("=== Updating RayCluster Example ===");

        try {
            ApiClient apiClient = K8sClientUtil.getK8sConfig();

            RayClusterConfig config =
                    new RayClusterBuilder()
                            .withClusterName("deployment-ray-cluster")
                            .withNamespace("datasource")
                            .withHeadCpu("4")
                            .withHeadMemory("16G")
                            .withWorkerReplicas(4)
                            .withWorkerCpu("2")
                            .withWorkerMemory("8G")
                            .build();

            RayClusterCreator creator = new RayClusterCreator();

            creator.updateRayCluster(apiClient, config);
            logger.info("RayCluster updated successfully");

        } catch (IOException e) {
            logger.error("Failed to load Kubernetes configuration", e);
        }
    }

    public static void deleteRayClusterExample() throws ApiException {
        logger.info("=== Deleting RayCluster Example ===");

        try {
            ApiClient apiClient = K8sClientUtil.getK8sConfig();

            RayClusterCreator creator = new RayClusterCreator();

            creator.deleteRayCluster(apiClient, "deployment-ray-cluster", "datasource");
            logger.info("RayCluster deleted successfully");

        } catch (IOException e) {
            logger.error("Failed to load Kubernetes configuration", e);
        }
    }
}

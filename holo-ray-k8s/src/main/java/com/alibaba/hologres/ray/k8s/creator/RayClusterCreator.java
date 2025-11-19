package com.alibaba.hologres.ray.k8s.creator;

import io.kubernetes.client.openapi.ApiClient;
import io.kubernetes.client.openapi.ApiException;
import io.kubernetes.client.openapi.apis.CustomObjectsApi;
import io.kubernetes.client.openapi.models.V1DeleteOptions;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import com.alibaba.hologres.ray.k8s.config.RayClusterConfig;
import com.alibaba.hologres.ray.k8s.model.K8sResourceUtil;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class RayClusterCreator {

    private static final Logger logger = LoggerFactory.getLogger(RayClusterCreator.class);
    private static final String GROUP = "ray.io";
    private static final String VERSION = "v1";
    private static final String PLURAL = "rayclusters";
    private final ObjectMapper objectMapper;

    public RayClusterCreator() {
        this.objectMapper = new ObjectMapper();
    }

    public void createRayCluster(ApiClient apiClient, RayClusterConfig config)
            throws IOException, ApiException, InterruptedException {
        String clusterName = config.getClusterName();
        String namespace = config.getNamespace();

        logger.info("Creating RayCluster: {} in namespace: {}", clusterName, namespace);

        CustomObjectsApi customApi = new CustomObjectsApi(apiClient);
        Object rayClusterBody = buildRayClusterBody(config);

        try {
            customApi.createNamespacedCustomObject(
                    GROUP, VERSION, namespace, PLURAL, rayClusterBody, "true", null, null);
            logger.info(
                    "Successfully created RayCluster: {} in namespace: {}", clusterName, namespace);
        } catch (ApiException e) {
            logger.error(
                    "Failed to create RayCluster: {} in namespace: {}", clusterName, namespace, e);
            throw e;
        }
    }

    public void updateRayCluster(ApiClient apiClient, RayClusterConfig config)
            throws IOException, ApiException {
        String clusterName = config.getClusterName();
        String namespace = config.getNamespace();

        logger.info("Updating RayCluster: {} in namespace: {}", clusterName, namespace);

        CustomObjectsApi customApi = new CustomObjectsApi(apiClient);
        Object rayClusterBody = buildRayClusterBody(config);

        try {
            customApi.replaceNamespacedCustomObject(
                    GROUP, VERSION, namespace, PLURAL, clusterName, rayClusterBody, "true", null);
            logger.info(
                    "Successfully updated RayCluster: {} in namespace: {}", clusterName, namespace);
        } catch (ApiException e) {
            logger.error(
                    "Failed to update RayCluster: {} in namespace: {}", clusterName, namespace, e);
            throw e;
        }
    }

    public void deleteRayCluster(ApiClient apiClient, String clusterName, String namespace)
            throws ApiException {
        logger.info("Deleting RayCluster: {} in namespace: {}", clusterName, namespace);

        CustomObjectsApi customApi = new CustomObjectsApi(apiClient);
        V1DeleteOptions deleteOptions = new V1DeleteOptions();
        deleteOptions.setGracePeriodSeconds(30L);

        try {
            customApi.deleteNamespacedCustomObject(
                    GROUP,
                    VERSION,
                    namespace,
                    PLURAL,
                    clusterName,
                    Integer.valueOf(30),
                    Boolean.FALSE,
                    null,
                    null,
                    deleteOptions);
            logger.info(
                    "Successfully deleted RayCluster: {} in namespace: {}", clusterName, namespace);
        } catch (ApiException e) {
            logger.error(
                    "Failed to delete RayCluster: {} in namespace: {}", clusterName, namespace, e);
            throw e;
        }
    }

    public Map<String, Object> getRayClusterStatus(
            ApiClient apiClient, String clusterName, String namespace) throws ApiException {
        logger.info("Getting status for RayCluster: {} in namespace: {}", clusterName, namespace);

        CustomObjectsApi customApi = new CustomObjectsApi(apiClient);

        try {
            Object result =
                    customApi.getNamespacedCustomObject(
                            GROUP, VERSION, namespace, PLURAL, clusterName);
            return (Map<String, Object>) result;
        } catch (ApiException e) {
            logger.error(
                    "Failed to get status for RayCluster: {} in namespace: {}",
                    clusterName,
                    namespace,
                    e);
            throw e;
        }
    }

    public String getRayClusterYaml(RayClusterConfig config) throws IOException {
        Object rayClusterBody = buildRayClusterBody(config);
        return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(rayClusterBody);
    }

    public void waitForClusterReady(
            ApiClient apiClient, String clusterName, String namespace, int timeoutSeconds)
            throws ApiException, InterruptedException {
        logger.info(
                "Waiting for RayCluster: {} to be ready (timeout: {} seconds)",
                clusterName,
                timeoutSeconds);

        long startTime = System.currentTimeMillis();
        long timeoutMillis = TimeUnit.SECONDS.toMillis(timeoutSeconds);

        while (System.currentTimeMillis() - startTime < timeoutMillis) {
            try {
                Map<String, Object> status = getRayClusterStatus(apiClient, clusterName, namespace);
                String phase = extractPhaseFromStatus(status);

                if ("Ready".equalsIgnoreCase(phase)) {
                    logger.info("RayCluster: {} is ready", clusterName);
                    return;
                }

                logger.debug("RayCluster: {} current phase: {}", clusterName, phase);

                Thread.sleep(5000);
            } catch (ApiException e) {
                if (e.getCode() != 404) {
                    logger.debug("Error checking cluster status, will retry", e);
                }
                Thread.sleep(5000);
            }
        }

        throw new RuntimeException(
                "Timeout waiting for RayCluster: " + clusterName + " to be ready");
    }

    private String extractPhaseFromStatus(Map<String, Object> status) {
        if (status == null) {
            return "Unknown";
        }

        Object statusObj = status.get("status");
        if (statusObj instanceof Map) {
            Map<String, Object> statusMap = (Map<String, Object>) statusObj;
            Object phase = statusMap.get("phase");
            return phase != null ? phase.toString() : "Pending";
        }

        return "Pending";
    }

    private Object buildRayClusterBody(RayClusterConfig config) {
        ObjectNode root = objectMapper.createObjectNode();

        root.put("apiVersion", "ray.io/v1");
        root.put("kind", "RayCluster");

        ObjectNode metadata = objectMapper.createObjectNode();
        metadata.put("name", config.getClusterName());
        metadata.put("namespace", config.getNamespace());
        root.set("metadata", metadata);

        ObjectNode spec = objectMapper.createObjectNode();

        buildHeadGroupSpec(spec, config);
        buildWorkerGroupSpecs(spec, config);
        buildRayStartParams(spec, config);

        if (config.isEnableAutoscaler()) {
            buildAutoscalerConfig(spec);
        }

        root.set("spec", spec);

        return root;
    }

    private void buildHeadGroupSpec(ObjectNode spec, RayClusterConfig config) {
        ObjectNode headGroupSpec = objectMapper.createObjectNode();
        headGroupSpec.put("replicas", config.getHeadReplicas());

        String image =
                K8sResourceUtil.buildImageName(config.getImageRepository(), config.getImageTag());

        ObjectNode template =
                buildPodTemplate(
                        config,
                        image,
                        config.getHeadCpuRequest(),
                        config.getHeadMemoryRequest(),
                        config.getHeadCpuLimit(),
                        config.getHeadMemoryLimit());

        headGroupSpec.set("template", template);

        spec.set("headGroupSpec", headGroupSpec);
    }

    private void buildWorkerGroupSpecs(ObjectNode spec, RayClusterConfig config) {
        ArrayNode workerGroupSpecs = objectMapper.createArrayNode();

        ObjectNode workerGroupSpec = objectMapper.createObjectNode();
        workerGroupSpec.put("name", config.getWorkerGroupName());
        workerGroupSpec.put("replicas", config.getWorkerReplicas());
        workerGroupSpec.put("minReplicas", config.getWorkerMinReplicas());
        workerGroupSpec.put("maxReplicas", config.getWorkerMaxReplicas());

        String image =
                K8sResourceUtil.buildImageName(config.getImageRepository(), config.getImageTag());

        ObjectNode template =
                buildPodTemplate(
                        config,
                        image,
                        config.getWorkerCpuRequest(),
                        config.getWorkerMemoryRequest(),
                        config.getWorkerCpuLimit(),
                        config.getWorkerMemoryLimit());

        workerGroupSpec.set("template", template);

        workerGroupSpecs.add(workerGroupSpec);
        spec.set("workerGroupSpecs", workerGroupSpecs);
    }

    private ObjectNode buildPodTemplate(
            RayClusterConfig config,
            String image,
            String cpuRequest,
            String memoryRequest,
            String cpuLimit,
            String memoryLimit) {
        ObjectNode template = objectMapper.createObjectNode();

        ObjectNode metadata = objectMapper.createObjectNode();
        ObjectNode labels = objectMapper.createObjectNode();
        labels.put("ray-cluster-name", config.getClusterName());
        metadata.set("labels", labels);
        template.set("metadata", metadata);

        ObjectNode spec = objectMapper.createObjectNode();

        ArrayNode containers = objectMapper.createArrayNode();
        ObjectNode container = objectMapper.createObjectNode();
        container.put("name", "ray-node");
        container.put("image", image);
        container.put("imagePullPolicy", config.getImagePullPolicy());

        Map<String, Object> resources =
                K8sResourceUtil.buildResources(cpuRequest, memoryRequest, cpuLimit, memoryLimit);
        container.putPOJO("resources", resources);

        if (!config.getContainerEnv().isEmpty()) {
            ArrayNode envArray = objectMapper.createArrayNode();
            for (Map.Entry<String, String> entry : config.getContainerEnv().entrySet()) {
                ObjectNode envVar = objectMapper.createObjectNode();
                envVar.put("name", entry.getKey());
                envVar.put("value", entry.getValue());
                envArray.add(envVar);
            }
            container.set("env", envArray);
        }

        containers.add(container);
        spec.set("containers", containers);

        if (!config.getNodeSelector().isEmpty()) {
            spec.putPOJO("nodeSelector", config.getNodeSelector());
        }

        if (!config.getTolerations().isEmpty()) {
            spec.putPOJO("tolerations", config.getTolerations());
        }

        if (!config.getAffinity().isEmpty()) {
            spec.putPOJO("affinity", config.getAffinity());
        }

        template.set("spec", spec);
        return template;
    }

    private void buildRayStartParams(ObjectNode spec, RayClusterConfig config) {
        if (!config.getRayStartParams().isEmpty()) {
            spec.putPOJO("rayStartParams", config.getRayStartParams());
        }
    }

    private void buildAutoscalerConfig(ObjectNode spec) {
        ObjectNode autoscalerOptions = objectMapper.createObjectNode();
        autoscalerOptions.put("resources", objectMapper.createArrayNode());
        autoscalerOptions.put("upscalingMode", "Default");
        autoscalerOptions.put("idleTimeoutSeconds", 60);

        spec.set("autoscalerOptions", autoscalerOptions);
    }
}

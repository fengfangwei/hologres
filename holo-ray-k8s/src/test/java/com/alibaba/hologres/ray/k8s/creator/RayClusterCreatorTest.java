package com.alibaba.hologres.ray.k8s.creator;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.alibaba.hologres.ray.k8s.builder.RayClusterBuilder;
import com.alibaba.hologres.ray.k8s.config.RayClusterConfig;

import org.junit.Before;
import org.junit.Test;

import java.io.IOException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class RayClusterCreatorTest {

    private RayClusterCreator creator;
    private ObjectMapper objectMapper;

    @Before
    public void setUp() {
        creator = new RayClusterCreator();
        objectMapper = new ObjectMapper();
    }

    @Test
    public void testGetRayClusterYamlBasicConfig() throws IOException {
        RayClusterConfig config =
                new RayClusterBuilder()
                        .withClusterName("test-cluster")
                        .withNamespace("test-ns")
                        .build();

        String yaml = creator.getRayClusterYaml(config);
        assertNotNull(yaml);
        assertTrue(yaml.contains("test-cluster"));
        assertTrue(yaml.contains("test-ns"));
        assertTrue(yaml.contains("RayCluster"));

        JsonNode node = objectMapper.readTree(yaml);
        assertEquals("ray.io/v1", node.get("apiVersion").asText());
        assertEquals("RayCluster", node.get("kind").asText());
        assertEquals("test-cluster", node.get("metadata").get("name").asText());
    }

    @Test
    public void testGetRayClusterYamlWithHeadConfig() throws IOException {
        RayClusterConfig config =
                new RayClusterBuilder()
                        .withClusterName("head-test")
                        .withHeadCpuRequest("2")
                        .withHeadCpuLimit("4")
                        .withHeadMemoryRequest("8G")
                        .withHeadMemoryLimit("16G")
                        .build();

        String yaml = creator.getRayClusterYaml(config);
        JsonNode node = objectMapper.readTree(yaml);

        JsonNode headSpec = node.get("spec").get("headGroupSpec");
        assertNotNull(headSpec);
        assertEquals(1, headSpec.get("replicas").asInt());

        JsonNode resources =
                headSpec.get("template").get("spec").get("containers").get(0).get("resources");
        assertEquals("2", resources.get("requests").get("cpu").asText());
        assertEquals("8G", resources.get("requests").get("memory").asText());
        assertEquals("4", resources.get("limits").get("cpu").asText());
        assertEquals("16G", resources.get("limits").get("memory").asText());
    }

    @Test
    public void testGetRayClusterYamlWithWorkerConfig() throws IOException {
        RayClusterConfig config =
                new RayClusterBuilder()
                        .withClusterName("worker-test")
                        .withWorkerReplicas(3)
                        .withWorkerMinReplicas(1)
                        .withWorkerMaxReplicas(5)
                        .withWorkerCpuRequest("1")
                        .withWorkerCpuLimit("2")
                        .withWorkerMemoryRequest("4G")
                        .withWorkerMemoryLimit("8G")
                        .build();

        String yaml = creator.getRayClusterYaml(config);
        JsonNode node = objectMapper.readTree(yaml);

        JsonNode workerSpecs = node.get("spec").get("workerGroupSpecs");
        assertNotNull(workerSpecs);
        assertTrue(workerSpecs.isArray());
        assertEquals(1, workerSpecs.size());

        JsonNode workerSpec = workerSpecs.get(0);
        assertEquals("workergroup", workerSpec.get("name").asText());
        assertEquals(3, workerSpec.get("replicas").asInt());
        assertEquals(1, workerSpec.get("minReplicas").asInt());
        assertEquals(5, workerSpec.get("maxReplicas").asInt());

        JsonNode resources =
                workerSpec.get("template").get("spec").get("containers").get(0).get("resources");
        assertEquals("1", resources.get("requests").get("cpu").asText());
        assertEquals("4G", resources.get("requests").get("memory").asText());
    }

    @Test
    public void testGetRayClusterYamlWithImage() throws IOException {
        RayClusterConfig config =
                new RayClusterBuilder()
                        .withClusterName("image-test")
                        .withImageRepository("docker.io/rayproject/ray")
                        .withImageTag("2.45.0")
                        .withImagePullPolicy("Always")
                        .build();

        String yaml = creator.getRayClusterYaml(config);
        JsonNode node = objectMapper.readTree(yaml);

        JsonNode headContainer =
                node.get("spec")
                        .get("headGroupSpec")
                        .get("template")
                        .get("spec")
                        .get("containers")
                        .get(0);
        assertEquals("docker.io/rayproject/ray:2.45.0", headContainer.get("image").asText());
        assertEquals("Always", headContainer.get("imagePullPolicy").asText());
    }

    @Test
    public void testGetRayClusterYamlWithEnvironmentVariables() throws IOException {
        RayClusterConfig config =
                new RayClusterBuilder()
                        .withClusterName("env-test")
                        .withContainerEnv("MY_VAR", "my_value")
                        .withContainerEnv("ANOTHER_VAR", "another_value")
                        .build();

        String yaml = creator.getRayClusterYaml(config);
        JsonNode node = objectMapper.readTree(yaml);

        JsonNode env =
                node.get("spec")
                        .get("headGroupSpec")
                        .get("template")
                        .get("spec")
                        .get("containers")
                        .get(0)
                        .get("env");
        assertNotNull(env);
        assertEquals(2, env.size());
    }

    @Test
    public void testGetRayClusterYamlWithAutoscaler() throws IOException {
        RayClusterConfig config =
                new RayClusterBuilder()
                        .withClusterName("autoscaler-test")
                        .withEnableAutoscaler(true)
                        .build();

        String yaml = creator.getRayClusterYaml(config);
        JsonNode node = objectMapper.readTree(yaml);

        JsonNode autoscalerOptions = node.get("spec").get("autoscalerOptions");
        assertNotNull(autoscalerOptions);
    }

    @Test
    public void testGetRayClusterYamlWithoutAutoscaler() throws IOException {
        RayClusterConfig config =
                new RayClusterBuilder()
                        .withClusterName("no-autoscaler-test")
                        .withEnableAutoscaler(false)
                        .build();

        String yaml = creator.getRayClusterYaml(config);
        JsonNode node = objectMapper.readTree(yaml);

        JsonNode autoscalerOptions = node.get("spec").get("autoscalerOptions");
        assertTrue(autoscalerOptions == null || autoscalerOptions.isNull());
    }

    @Test
    public void testGetRayClusterYamlCompleteConfig() throws IOException {
        RayClusterConfig config =
                new RayClusterBuilder()
                        .withClusterName("complete-test")
                        .withNamespace("production")
                        .withRayVersion("2.46.0")
                        .withImageRepository("registry.cn-beijing.aliyuncs.com/rayproject/ray")
                        .withImageTag("2.46.0.0e19ea")
                        .withHeadCpu("4")
                        .withHeadMemory("16G")
                        .withWorkerGroupName("default-workers")
                        .withWorkerReplicas(3)
                        .withWorkerMinReplicas(1)
                        .withWorkerMaxReplicas(10)
                        .withWorkerCpu("2")
                        .withWorkerMemory("8G")
                        .withEnableAutoscaler(true)
                        .build();

        String yaml = creator.getRayClusterYaml(config);
        assertNotNull(yaml);
        assertTrue(yaml.contains("complete-test"));
        assertTrue(yaml.contains("production"));
        assertTrue(yaml.contains("4"));
        assertTrue(yaml.contains("16G"));
    }
}

package com.alibaba.hologres.ray.k8s.builder;

import com.alibaba.hologres.ray.k8s.config.RayClusterConfig;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class RayClusterBuilderTest {

    private RayClusterBuilder builder;

    @Before
    public void setUp() {
        builder = new RayClusterBuilder();
    }

    @Test
    public void testBuilderWithClusterName() {
        RayClusterConfig config = builder.withClusterName("my-ray-cluster").build();

        assertEquals("my-ray-cluster", config.getClusterName());
    }

    @Test
    public void testBuilderWithAllParameters() {
        RayClusterConfig config =
                builder.withClusterName("test-cluster")
                        .withNamespace("test-namespace")
                        .withRayVersion("2.46.0")
                        .withImageTag("2.46.0.0e19ea")
                        .withHeadCpu("2")
                        .withHeadMemory("8G")
                        .withWorkerReplicas(3)
                        .withWorkerMemory("4G")
                        .withWorkerMinReplicas(1)
                        .withWorkerMaxReplicas(5)
                        .withEnableAutoscaler(true)
                        .build();

        assertEquals("test-cluster", config.getClusterName());
        assertEquals("test-namespace", config.getNamespace());
        assertEquals("2.46.0", config.getRayVersion());
        assertEquals("2.46.0.0e19ea", config.getImageTag());
        assertEquals("2", config.getHeadCpuRequest());
        assertEquals("2", config.getHeadCpuLimit());
        assertEquals("8G", config.getHeadMemoryRequest());
        assertEquals("8G", config.getHeadMemoryLimit());
        assertEquals(3, config.getWorkerReplicas());
        assertEquals("4G", config.getWorkerMemoryRequest());
        assertEquals("4G", config.getWorkerMemoryLimit());
        assertEquals(1, config.getWorkerMinReplicas());
        assertEquals(5, config.getWorkerMaxReplicas());
        assertTrue(config.isEnableAutoscaler());
    }

    @Test
    public void testBuilderWithDefaultValues() {
        RayClusterConfig config = builder.withClusterName("default-cluster").build();

        assertEquals("default-cluster", config.getClusterName());
        assertEquals("datasource", config.getNamespace());
        assertEquals("2.46.0", config.getRayVersion());
        assertEquals(
                "registry.cn-beijing.aliyuncs.com/rayproject/ray", config.getImageRepository());
        assertEquals("2.46.0.0e19ea", config.getImageTag());
        assertEquals("IfNotPresent", config.getImagePullPolicy());
        assertEquals("1", config.getHeadCpuRequest());
        assertEquals("4G", config.getHeadMemoryRequest());
        assertEquals(1, config.getWorkerReplicas());
        assertEquals(1, config.getWorkerMinReplicas());
        assertEquals(3, config.getWorkerMaxReplicas());
        assertTrue(config.isEnableAutoscaler());
    }

    @Test
    public void testBuilderWithCustomImageRepository() {
        RayClusterConfig config =
                builder.withClusterName("test-cluster")
                        .withImageRepository("docker.io/rayproject/ray")
                        .withImageTag("2.45.0")
                        .build();

        assertEquals("docker.io/rayproject/ray", config.getImageRepository());
        assertEquals("2.45.0", config.getImageTag());
    }

    @Test
    public void testBuilderWithEnvironmentVariables() {
        RayClusterConfig config =
                builder.withClusterName("test-cluster")
                        .withContainerEnv("MY_ENV_VAR", "test_value")
                        .withContainerEnv("ANOTHER_VAR", "another_value")
                        .build();

        assertEquals("test_value", config.getContainerEnv().get("MY_ENV_VAR"));
        assertEquals("another_value", config.getContainerEnv().get("ANOTHER_VAR"));
        assertEquals(2, config.getContainerEnv().size());
    }

    @Test
    public void testBuilderWithNodeSelector() {
        RayClusterConfig config =
                builder.withClusterName("test-cluster")
                        .withNodeSelector("disktype", "ssd")
                        .withNodeSelector("gpu", "true")
                        .build();

        assertEquals("ssd", config.getNodeSelector().get("disktype"));
        assertEquals("true", config.getNodeSelector().get("gpu"));
    }

    @Test
    public void testBuilderValidatesClusterName() {
        try {
            builder.build();
            assertTrue("Should have thrown IllegalArgumentException", false);
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Cluster name"));
        }
    }

    @Test
    public void testBuilderValidatesWorkerReplicas() {
        try {
            builder.withClusterName("test").withWorkerReplicas(10).withWorkerMaxReplicas(5).build();
            assertTrue("Should have thrown IllegalArgumentException", false);
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("replicas"));
        }
    }

    @Test
    public void testBuilderWithHeadMemorySeparately() {
        RayClusterConfig config =
                builder.withClusterName("test-cluster")
                        .withHeadMemoryRequest("6G")
                        .withHeadMemoryLimit("8G")
                        .build();

        assertEquals("6G", config.getHeadMemoryRequest());
        assertEquals("8G", config.getHeadMemoryLimit());
    }

    @Test
    public void testBuilderWithWorkerMemorySeparately() {
        RayClusterConfig config =
                builder.withClusterName("test-cluster")
                        .withWorkerMemoryRequest("2G")
                        .withWorkerMemoryLimit("4G")
                        .build();

        assertEquals("2G", config.getWorkerMemoryRequest());
        assertEquals("4G", config.getWorkerMemoryLimit());
    }

    @Test
    public void testBuilderDisablesAutoscaler() {
        RayClusterConfig config =
                builder.withClusterName("test-cluster").withEnableAutoscaler(false).build();

        assertFalse(config.isEnableAutoscaler());
    }

    @Test
    public void testBuilderChaining() {
        RayClusterConfig config =
                builder.withClusterName("chain-test")
                        .withNamespace("custom-ns")
                        .withHeadCpu("4")
                        .withHeadMemory("16G")
                        .withWorkerCpu("2")
                        .withWorkerMemory("8G")
                        .withWorkerReplicas(5)
                        .withWorkerMinReplicas(2)
                        .withWorkerMaxReplicas(10)
                        .build();

        assertEquals("chain-test", config.getClusterName());
        assertEquals("custom-ns", config.getNamespace());
        assertEquals("4", config.getHeadCpuRequest());
        assertEquals("16G", config.getHeadMemoryRequest());
        assertEquals("2", config.getWorkerCpuRequest());
        assertEquals("8G", config.getWorkerMemoryRequest());
        assertEquals(5, config.getWorkerReplicas());
        assertEquals(2, config.getWorkerMinReplicas());
        assertEquals(10, config.getWorkerMaxReplicas());
    }
}

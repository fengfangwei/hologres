package com.alibaba.hologres.ray.k8s.config;

import com.alibaba.hologres.ray.k8s.model.K8sResourceUtil;

import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class K8sResourceUtilTest {

    @Test
    public void testBuildResourceRequests() {
        Map<String, String> requests = K8sResourceUtil.buildResourceRequests("2", "8G");

        assertEquals("2", requests.get("cpu"));
        assertEquals("8G", requests.get("memory"));
        assertEquals(2, requests.size());
    }

    @Test
    public void testBuildResourceLimits() {
        Map<String, String> limits = K8sResourceUtil.buildResourceLimits("4", "16G");

        assertEquals("4", limits.get("cpu"));
        assertEquals("16G", limits.get("memory"));
        assertEquals(2, limits.size());
    }

    @Test
    public void testBuildResources() {
        Map<String, Object> resources = K8sResourceUtil.buildResources("2", "8G", "4", "16G");

        assertTrue(resources.containsKey("requests"));
        assertTrue(resources.containsKey("limits"));

        Map<String, String> requests = (Map<String, String>) resources.get("requests");
        assertEquals("2", requests.get("cpu"));
        assertEquals("8G", requests.get("memory"));

        Map<String, String> limits = (Map<String, String>) resources.get("limits");
        assertEquals("4", limits.get("cpu"));
        assertEquals("16G", limits.get("memory"));
    }

    @Test
    public void testBuildImageName() {
        String imageName =
                K8sResourceUtil.buildImageName(
                        "registry.cn-beijing.aliyuncs.com/rayproject/ray", "2.46.0.0e19ea");

        assertEquals("registry.cn-beijing.aliyuncs.com/rayproject/ray:2.46.0.0e19ea", imageName);
    }

    @Test
    public void testIsValidCpuFormat() {
        assertTrue(K8sResourceUtil.isValidCpuFormat("1"));
        assertTrue(K8sResourceUtil.isValidCpuFormat("2.5"));
        assertTrue(K8sResourceUtil.isValidCpuFormat("100m"));
        assertTrue(K8sResourceUtil.isValidCpuFormat("500m"));

        assertFalse(K8sResourceUtil.isValidCpuFormat(null));
        assertFalse(K8sResourceUtil.isValidCpuFormat(""));
        assertFalse(K8sResourceUtil.isValidCpuFormat("abc"));
        assertFalse(K8sResourceUtil.isValidCpuFormat("1.2.3"));
    }

    @Test
    public void testIsValidMemoryFormat() {
        assertTrue(K8sResourceUtil.isValidMemoryFormat("1024"));
        assertTrue(K8sResourceUtil.isValidMemoryFormat("512Mi"));
        assertTrue(K8sResourceUtil.isValidMemoryFormat("1Gi"));
        assertTrue(K8sResourceUtil.isValidMemoryFormat("2G"));
        assertTrue(K8sResourceUtil.isValidMemoryFormat("100Ki"));
        assertTrue(K8sResourceUtil.isValidMemoryFormat("1Ti"));

        assertFalse(K8sResourceUtil.isValidMemoryFormat(null));
        assertFalse(K8sResourceUtil.isValidMemoryFormat(""));
        assertFalse(K8sResourceUtil.isValidMemoryFormat("abc"));
        assertFalse(K8sResourceUtil.isValidMemoryFormat("1.5G"));
    }

    @Test
    public void testIsValidMemoryFormatEdgeCases() {
        assertTrue(K8sResourceUtil.isValidMemoryFormat("4G"));
        assertTrue(K8sResourceUtil.isValidMemoryFormat("3Gi"));
        assertTrue(K8sResourceUtil.isValidMemoryFormat("512M"));
    }
}

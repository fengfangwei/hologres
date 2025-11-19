package com.alibaba.hologres.ray.k8s.model;

import java.util.HashMap;
import java.util.Map;

public class K8sResourceUtil {

    private K8sResourceUtil() {}

    public static Map<String, String> buildResourceRequests(
            String cpuRequest, String memoryRequest) {
        Map<String, String> requests = new HashMap<>();
        requests.put("cpu", cpuRequest);
        requests.put("memory", memoryRequest);
        return requests;
    }

    public static Map<String, String> buildResourceLimits(String cpuLimit, String memoryLimit) {
        Map<String, String> limits = new HashMap<>();
        limits.put("cpu", cpuLimit);
        limits.put("memory", memoryLimit);
        return limits;
    }

    public static Map<String, Object> buildResources(
            String cpuRequest, String memoryRequest, String cpuLimit, String memoryLimit) {
        Map<String, Object> resources = new HashMap<>();
        resources.put("requests", buildResourceRequests(cpuRequest, memoryRequest));
        resources.put("limits", buildResourceLimits(cpuLimit, memoryLimit));
        return resources;
    }

    public static String buildImageName(String imageRepository, String imageTag) {
        return imageRepository + ":" + imageTag;
    }

    public static boolean isValidCpuFormat(String cpu) {
        if (cpu == null || cpu.trim().isEmpty()) {
            return false;
        }
        String trimmed = cpu.trim();
        if (trimmed.endsWith("m")) {
            return trimmed.substring(0, trimmed.length() - 1).matches("\\d+");
        }
        return trimmed.matches("\\d+(\\.\\d+)?");
    }

    public static boolean isValidMemoryFormat(String memory) {
        if (memory == null || memory.trim().isEmpty()) {
            return false;
        }
        String trimmed = memory.trim();
        String units = "KiMiGiTi";
        char suffix = trimmed.charAt(trimmed.length() - 1);

        if (trimmed.length() == 1) {
            return trimmed.matches("\\d+");
        }

        if (trimmed.endsWith("Gi")
                || trimmed.endsWith("Mi")
                || trimmed.endsWith("Ki")
                || trimmed.endsWith("Ti")) {
            return trimmed.substring(0, trimmed.length() - 2).matches("\\d+");
        }

        if (units.indexOf(suffix) != -1) {
            return trimmed.substring(0, trimmed.length() - 1).matches("\\d+");
        }

        return trimmed.matches("\\d+");
    }
}

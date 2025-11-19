package com.alibaba.hologres.ray.k8s.model;

import io.kubernetes.client.openapi.ApiClient;
import io.kubernetes.client.util.Config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public class K8sClientUtil {

    private static final Logger logger = LoggerFactory.getLogger(K8sClientUtil.class);

    private K8sClientUtil() {}

    public static ApiClient getK8sConfig() throws IOException {
        logger.debug("Loading Kubernetes client configuration");

        try {
            ApiClient client = Config.defaultClient();
            logger.info("Successfully loaded Kubernetes client configuration from default sources");
            return client;
        } catch (IOException e) {
            logger.error("Failed to load Kubernetes client configuration", e);
            throw new IOException("Failed to initialize Kubernetes client: " + e.getMessage(), e);
        }
    }

    public static ApiClient getK8sConfig(String kubeConfigPath) throws IOException {
        logger.debug("Loading Kubernetes client configuration from: {}", kubeConfigPath);

        try {
            ApiClient client = Config.fromConfig(kubeConfigPath);
            logger.info(
                    "Successfully loaded Kubernetes client configuration from: {}", kubeConfigPath);
            return client;
        } catch (IOException e) {
            logger.error(
                    "Failed to load Kubernetes client configuration from: {}", kubeConfigPath, e);
            throw new IOException("Failed to initialize Kubernetes client: " + e.getMessage(), e);
        }
    }
}

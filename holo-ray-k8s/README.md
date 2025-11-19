# Alibaba Hologres Ray K8s Tools

A comprehensive Java library for configuring and deploying Ray clusters on Kubernetes with KubeRay Operator support.

## Features

- **Flexible Configuration**: Easy-to-use builder pattern for configuring Ray cluster resources
- **K8s Integration**: Direct deployment to Kubernetes clusters via KubeRay Operator
- **Cluster Management**: Create, update, delete, and monitor Ray clusters
- **Default Values**: Sensible defaults with full customization capability
- **Type Safety**: Strongly-typed configuration with validation

## Requirements

- Java 8 or higher
- Kubernetes client library (io.kubernetes:client-java:6.0.0+)
- KubeRay Operator installed on K8s cluster
- Valid kubeconfig for K8s cluster access

## Installation

Add the dependency to your `pom.xml`:

```xml
<dependency>
    <groupId>com.alibaba.hologres</groupId>
    <artifactId>holo-ray-k8s</artifactId>
    <version>1.5.1-SNAPSHOT</version>
</dependency>
```

## Quick Start

### Basic Usage

```java
import com.alibaba.hologres.ray.k8s.builder.RayClusterBuilder;
import com.alibaba.hologres.ray.k8s.config.RayClusterConfig;

RayClusterConfig config = new RayClusterBuilder()
    .withClusterName("my-ray-cluster")
    .withNamespace("datasource")
    .withHeadCpuRequest("2")
    .withHeadMemory("8G")
    .withWorkerReplicas(3)
    .withWorkerMemory("4G")
    .build();
```

### Deploy to Kubernetes

```java
import com.alibaba.hologres.ray.k8s.creator.RayClusterCreator;
import com.alibaba.hologres.ray.k8s.model.K8sClientUtil;
import io.kubernetes.client.openapi.ApiClient;

ApiClient apiClient = K8sClientUtil.getK8sConfig();
RayClusterCreator creator = new RayClusterCreator();

creator.createRayCluster(apiClient, config);
creator.waitForClusterReady(apiClient, "my-ray-cluster", "datasource", 300);
```

## Core Components

### 1. RayClusterConfig

Configuration container with all Ray cluster parameters.

**Global Configuration:**
- `clusterName`: Ray cluster name
- `namespace`: Kubernetes namespace (default: `datasource`)
- `rayVersion`: Ray version (default: `2.46.0`)
- `imageRepository`: Container image repository
- `imageTag`: Container image tag
- `imagePullPolicy`: Image pull policy (default: `IfNotPresent`)

**Head Configuration:**
- `headCpuRequest`: Head CPU request (default: `1`)
- `headCpuLimit`: Head CPU limit (default: `1`)
- `headMemoryRequest`: Head memory request (default: `4G`)
- `headMemoryLimit`: Head memory limit (default: `4G`)

**Worker Configuration:**
- `workerGroupName`: Worker group name (default: `workergroup`)
- `workerReplicas`: Initial worker pod count (default: `1`)
- `workerMinReplicas`: Minimum worker pods (default: `1`)
- `workerMaxReplicas`: Maximum worker pods (default: `3`)
- `workerCpuRequest`: Worker CPU request (default: `1`)
- `workerCpuLimit`: Worker CPU limit (default: `1`)
- `workerMemoryRequest`: Worker memory request (default: `3G`)
- `workerMemoryLimit`: Worker memory limit (default: `3G`)

**Advanced Configuration:**
- `containerEnv`: Environment variables
- `rayStartParams`: Ray startup parameters
- `nodeSelector`: Kubernetes node selectors
- `tolerations`: Pod tolerations
- `affinity`: Pod affinity rules
- `enableAutoscaler`: Enable autoscaling (default: `true`)

### 2. RayClusterBuilder

Fluent builder for creating configurations.

```java
RayClusterConfig config = new RayClusterBuilder()
    .withClusterName("my-cluster")
    .withNamespace("production")
    .withHeadCpu("4")
    .withHeadMemory("16G")
    .withWorkerReplicas(5)
    .withWorkerCpu("2")
    .withWorkerMemory("8G")
    .withContainerEnv("MY_VAR", "value")
    .withNodeSelector("gpu", "true")
    .withEnableAutoscaler(true)
    .build();
```

### 3. RayClusterCreator

Manages cluster lifecycle on Kubernetes.

```java
RayClusterCreator creator = new RayClusterCreator();

// Create cluster
creator.createRayCluster(apiClient, config);

// Wait for ready
creator.waitForClusterReady(apiClient, "my-cluster", "datasource", 300);

// Get status
Map<String, Object> status = creator.getRayClusterStatus(apiClient, "my-cluster", "datasource");

// Update cluster
creator.updateRayCluster(apiClient, config);

// Delete cluster
creator.deleteRayCluster(apiClient, "my-cluster", "datasource");

// Get YAML
String yaml = creator.getRayClusterYaml(config);
```

### 4. K8sClientUtil

Kubernetes client utilities.

```java
// Load from default kubeconfig
ApiClient client = K8sClientUtil.getK8sConfig();

// Load from specific kubeconfig
ApiClient client = K8sClientUtil.getK8sConfig("/path/to/kubeconfig");
```

### 5. K8sResourceUtil

Resource validation and formatting utilities.

```java
// Validate CPU format
boolean valid = K8sResourceUtil.isValidCpuFormat("2");
boolean valid = K8sResourceUtil.isValidCpuFormat("500m");

// Validate memory format
boolean valid = K8sResourceUtil.isValidMemoryFormat("4G");
boolean valid = K8sResourceUtil.isValidMemoryFormat("512Mi");

// Build resource specifications
Map<String, Object> resources = K8sResourceUtil.buildResources(
    "2", "8G", "4", "16G"
);
```

## Advanced Examples

### With Environment Variables

```java
Map<String, String> env = new HashMap<>();
env.put("RAY_memory", "2000000000");
env.put("RAY_object_store_memory", "1000000000");

RayClusterConfig config = new RayClusterBuilder()
    .withClusterName("env-cluster")
    .withContainerEnv(env)
    .build();
```

### With Node Affinity

```java
RayClusterConfig config = new RayClusterBuilder()
    .withClusterName("affinitive-cluster")
    .withNodeSelector("disktype", "ssd")
    .withNodeSelector("ray-node-type", "compute")
    .build();
```

### Custom Image

```java
RayClusterConfig config = new RayClusterBuilder()
    .withClusterName("custom-image-cluster")
    .withImageRepository("docker.io/rayproject/ray")
    .withImageTag("2.45.0")
    .withImagePullPolicy("Always")
    .build();
```

### Autoscaling Configuration

```java
RayClusterConfig config = new RayClusterBuilder()
    .withClusterName("autoscaling-cluster")
    .withWorkerMinReplicas(1)
    .withWorkerMaxReplicas(100)
    .withEnableAutoscaler(true)
    .build();
```

## Error Handling

The library provides comprehensive error handling:

```java
try {
    ApiClient apiClient = K8sClientUtil.getK8sConfig();
    RayClusterCreator creator = new RayClusterCreator();
    
    RayClusterConfig config = new RayClusterBuilder()
        .withClusterName("my-cluster")
        .build();
    
    creator.createRayCluster(apiClient, config);
} catch (IllegalArgumentException e) {
    logger.error("Invalid configuration: {}", e.getMessage());
} catch (ApiException e) {
    logger.error("Kubernetes API error: {}", e.getMessage());
} catch (IOException e) {
    logger.error("IO error: {}", e.getMessage());
}
```

## Validation

The builder performs validation during `build()`:

- Cluster name must not be empty
- Worker replicas must be >= minReplicas
- Worker replicas must be <= maxReplicas
- minReplicas must be <= maxReplicas

## Logging

The library uses SLF4J for logging. Configure logging in your application:

```properties
# logback.xml
<logger name="com.alibaba.hologres.ray.k8s" level="INFO"/>
```

## Running Tests

```bash
mvn clean test
```

## Building

```bash
mvn clean package
```

## Default Configuration

Default values are optimized for typical workloads:

| Parameter | Default |
|-----------|---------|
| namespace | datasource |
| rayVersion | 2.46.0 |
| imageRepository | registry.cn-beijing.aliyuncs.com/rayproject/ray |
| imageTag | 2.46.0.0e19ea |
| imagePullPolicy | IfNotPresent |
| headCpuRequest | 1 |
| headCpuLimit | 1 |
| headMemoryRequest | 4G |
| headMemoryLimit | 4G |
| workerGroupName | workergroup |
| workerReplicas | 1 |
| workerMinReplicas | 1 |
| workerMaxReplicas | 3 |
| workerCpuRequest | 1 |
| workerCpuLimit | 1 |
| workerMemoryRequest | 3G |
| workerMemoryLimit | 3G |
| enableAutoscaler | true |

## License

Apache License 2.0

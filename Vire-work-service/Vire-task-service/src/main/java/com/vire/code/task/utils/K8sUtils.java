package com.vire.code.task.utils;

import io.fabric8.kubernetes.api.model.Container;
import io.fabric8.kubernetes.api.model.EnvVar;
import io.fabric8.kubernetes.api.model.Pod;
import io.fabric8.kubernetes.api.model.PodList;
import io.fabric8.kubernetes.api.model.apps.Deployment;
import io.fabric8.kubernetes.client.KubernetesClient;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * @author limeijin@vire.cn
 * @since 2025/2/27 17:35
 */
@Component
@Slf4j
public class K8sUtils {
    private static KubernetesClient kubernetesClient = null;

    public K8sUtils(@Autowired(required = false) KubernetesClient client) {
        kubernetesClient = client;
    }

    public static void deletePodByHost(String host) {
        PodList podList = kubernetesClient.pods().list();
        for (Pod pod : podList.getItems()) {
            String podIP = pod.getStatus().getPodIP();
            if (host.equals(podIP)) {
                kubernetesClient.pods()
                        .inNamespace(pod.getMetadata().getNamespace())
                        .withName(pod.getMetadata().getName())
                        .delete();
            }
        }
    }

    public static void waitDeploymentFullReady(String namespace) {
        try {
            kubernetesClient.apps()
                    .deployments()
                    .withName(namespace)
                    .waitUntilCondition(deployment -> deployment.getStatus().getUnavailableReplicas() == 0, 1, TimeUnit.MINUTES);
        } catch (InterruptedException e) {
            log.info("等待pod启动超时");
        }
    }

    public static void addEnvToContainer(Container container, Map<String, String> env) {
        List<EnvVar> list = container.getEnv();
        env.forEach((k, v) -> {
            boolean found = false;
            for (EnvVar envVar : list) {
                if (envVar.getName().equals(k)) {
                    envVar.setValue(v);
                    found = true;
                    break;
                }
            }
            if (!found) {
                list.add(new EnvVar(k, v, null));
            }
        });
        log.info("容器({})环境变量：{}", container.getName(), list);
    }

    @SneakyThrows
    public static void copyNewService(String oldDeployment, String newDeployment, String oldServiceName, String newServiceName, Map<String, String> env) {
        List<Deployment> deploymentList = kubernetesClient.apps().deployments().list().getItems();
        for (Deployment deployment : deploymentList) {
            if (!deployment.getMetadata().getName().equals(oldDeployment)) {
                continue;
            }
            deployment.getMetadata().setResourceVersion(null);
            deployment.getMetadata().setName(newDeployment);
            //重置数量为1
            deployment.getSpec().setReplicas(1);
            List<Container> containers = deployment.getSpec().getTemplate().getSpec().getContainers();
            for (Container container : containers) {
                addEnvToContainer(container, env);
            }
            kubernetesClient.apps().deployments().create(deployment);
            break;
        }

        io.fabric8.kubernetes.api.model.Service service = kubernetesClient.services().withName(oldServiceName).get();
        service.getMetadata().setName(newServiceName);
        kubernetesClient.services().create(service);
    }


    @SneakyThrows
    public static void restartDeploymentPods(String deploymentName, Map<String, String> env) {
        Deployment deployment = kubernetesClient.apps().deployments().withName(deploymentName).get();
        if (deployment == null) {
            return;
        }
        List<Container> containers = deployment.getSpec().getTemplate().getSpec().getContainers();
        for (Container container : containers) {
            K8sUtils.addEnvToContainer(container, env);
        }
        kubernetesClient.apps().deployments().withName(deploymentName).replace(deployment);
    }
}

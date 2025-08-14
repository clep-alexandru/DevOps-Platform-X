package example.devops.services;

import example.devops.repository.PodRepository;
import example.devops.repository.NodeRepository;
import example.devops.entity.Cluster;
import example.devops.entity.Pod;
import example.platform.PodDto;
import io.fabric8.kubernetes.api.model.StatusDetails;
import io.fabric8.kubernetes.client.Config;
import io.fabric8.kubernetes.client.ConfigBuilder;
import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.kubernetes.client.KubernetesClientBuilder;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class PodService {

    private static final Logger logger = LoggerFactory.getLogger(PodService.class);

    @Autowired
    private PodRepository podRepository;

    @Autowired
    private NodeRepository nodeRepository;

    public List<Pod> getAllPods() {
        return podRepository.findAll();
    }

    public List<Pod> getPodsByNodeId(UUID nodeId) {
        return podRepository.findByNodeId(nodeId);
    }

    public Pod getPodById(UUID id) {
        return podRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pod-ul nu a fost găsit cu id-ul: " + id));
    }

    public List<Pod> getPodsByClusterId(UUID clusterId) {
    return podRepository.findByClusterId(clusterId);
}


    public Integer getPodCountByCluster(UUID clusterId) {
        return podRepository.findByClusterId(clusterId).size();
    }

    public Integer getPodCountByNode(UUID nodeId) {
        return podRepository.findByNodeId(nodeId).size();
    }

    public void syncPodsFromKubernetes(Cluster cluster, KubernetesClient client) {
        try {
            List<io.fabric8.kubernetes.api.model.Pod> k8sPods = client.pods().inAnyNamespace().list().getItems();

            List<Pod> existingPods = podRepository.findByClusterId(cluster.getId());
            podRepository.deleteAll(existingPods);

            for (io.fabric8.kubernetes.api.model.Pod k8sPod : k8sPods) {
                if (k8sPod.getMetadata() == null) continue;

                Pod pod = new Pod();
                pod.setName(k8sPod.getMetadata().getName());
                pod.setNamespace(k8sPod.getMetadata().getNamespace());
                pod.setCluster(cluster);
                pod.setLabels(k8sPod.getMetadata().getLabels());

                if (k8sPod.getStatus() != null) {
                    pod.setPhase(k8sPod.getStatus().getPhase());
                    pod.setPodIP(k8sPod.getStatus().getPodIP());
                    pod.setHostIP(k8sPod.getStatus().getHostIP());
                    pod.setStatus(determinePodStatus(k8sPod));

                    if (k8sPod.getStatus().getContainerStatuses() != null) {
                        int totalRestarts = k8sPod.getStatus().getContainerStatuses().stream()
                                .mapToInt(cs -> cs.getRestartCount() != null ? cs.getRestartCount() : 0)
                                .sum();
                        pod.setRestartCount(totalRestarts);
                    }
                }

                if (k8sPod.getSpec() != null && k8sPod.getSpec().getNodeName() != null) {
                    nodeRepository.findByNameAndClusterId(k8sPod.getSpec().getNodeName(), cluster.getId())
                            .ifPresent(pod::setNode);
                }

                podRepository.save(pod);
            }

        } catch (Exception e) {
            logger.error("Eroare la sincronizarea podurilor pentru clusterul: {}", cluster.getName(), e);
            throw new RuntimeException("Eroare la sincronizarea podurilor", e);
        }
    }

    private String determinePodStatus(io.fabric8.kubernetes.api.model.Pod k8sPod) {
        if (k8sPod.getStatus() == null) {
            return "Unknown";
        }

        String phase = k8sPod.getStatus().getPhase();

        switch (phase) {
            case "Running":
                return "Running";
            case "Pending":
                return "Pending";
            case "Succeeded":
                return "Succeeded";
            case "Failed":
                return "Failed";
            case "Unknown":
            default:
                return "Unknown";
        }
    }

    public PodDto convertToDTO(Pod pod) {
        PodDto dto = new PodDto();
        dto.setId(pod.getId());
        dto.setName(pod.getName());
        dto.setNamespace(pod.getNamespace());
        dto.setStatus(pod.getStatus());
        dto.setPhase(pod.getPhase());
        dto.setPodIP(pod.getPodIP());
        dto.setHostIP(pod.getHostIP());
        dto.setRestartCount(pod.getRestartCount());
        dto.setLabels(pod.getLabels());
        return dto;
    }

    private KubernetesClient buildClient(String endpoint, String token) {
        Config config = new ConfigBuilder()
                .withMasterUrl(endpoint)
                .withOauthToken(token)
                .withTrustCerts()
                .build();

        return new KubernetesClientBuilder().withConfig(config).build();
    }

    public boolean DeletePod(Cluster cluster, String namespace, String podName) {
        try {
            KubernetesClient client = buildClient(cluster.getEndpoint(), cluster.getToken()) ;
            List<StatusDetails> statusDetails = client.pods().inNamespace(namespace)
                    .withName(podName).delete();
            podRepository.deleteByName(podName);

            return statusDetails != null && !statusDetails.isEmpty();
        } catch (Exception e) {
            throw new RuntimeException("Nu am putut sterge pod-ul: " + e.getMessage(), e);
        }

    }
}

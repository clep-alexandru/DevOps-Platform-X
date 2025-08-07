package example.devops.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import io.fabric8.kubernetes.client.KubernetesClient;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import example.devops.entity.Cluster;
import example.devops.entity.Node;
import example.platform.NodeDto;
import example.devops.repository.NodeRepository;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class NodeService {
    private static final Logger logger = LoggerFactory.getLogger(NodeService.class);

    @Autowired
    private NodeRepository nodeRepository;

    public List<Node> getAllNodes() {
        return nodeRepository.findAll();
    }

    public List<Node> getNodesByClusterId(UUID clusterId) {
        return nodeRepository.findByClusterId(clusterId);

    }

    public Node getNodeById(UUID id) {
        return nodeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Node nu a fost gasit cu id-ul: " + id));
    }

    public Integer getNodeCountByCluster(UUID clusterId) {
        return nodeRepository.findByClusterId(clusterId).size();
    }

    public void syncNodesFromKubernetes(Cluster cluster, KubernetesClient client) {
        try {
            List<io.fabric8.kubernetes.api.model.Node> k8sNodes = client.nodes().list().getItems();

            List<Node> existingNodes = nodeRepository.findByClusterId(cluster.getId());
            nodeRepository.deleteAll(existingNodes);

            for (io.fabric8.kubernetes.api.model.Node k8sNode : k8sNodes) {
                Node node = new Node();
                node.setName(k8sNode.getMetadata().getName());
                node.setCluster(cluster);

                if (k8sNode.getStatus() != null && k8sNode.getStatus().getConditions() != null) {
                    boolean ready = k8sNode.getStatus().getConditions().stream()
                            .anyMatch(condition -> "Ready".equals(condition.getType()) &&
                                                  "True".equals(condition.getStatus()));
                    node.setStatus(ready ? "Ready" : "NotReady");                              
                }

                if (k8sNode.getStatus() != null && k8sNode.getStatus().getNodeInfo() != null) {
                    var nodeInfo = k8sNode.getStatus().getNodeInfo();
                    node.setKubeletVersion(nodeInfo.getKubeletVersion());
                    node.setOperatingSystem(nodeInfo.getOperatingSystem());
                    node.setArchitecture(nodeInfo.getArchitecture());
                }

                if (k8sNode.getStatus() != null) {
                    var capacity = k8sNode.getStatus().getCapacity();
                    var allocatable = k8sNode.getStatus().getAllocatable();
                    
                    if (capacity != null) {
                        node.setCpuCapacity(capacity.get("cpu") != null ? capacity.get("cpu").getAmount() : null);
                        node.setMemoryCapacity(capacity.get("memory") != null ? capacity.get("memory").getAmount() : null);
                        node.setStorageCapacity(capacity.get("ephemeral-storage") != null ? 
                            capacity.get("ephemeral-storage").getAmount() : null);
                    }
                    
                    if (allocatable != null) {
                        node.setCpuAllocatable(allocatable.get("cpu") != null ? allocatable.get("cpu").getAmount() : null);
                        node.setMemoryAllocatable(allocatable.get("memory") != null ? allocatable.get("memory").getAmount() : null);
                        node.setStorageAllocatable(allocatable.get("ephemeral-storage") != null ? 
                            allocatable.get("ephemeral-storage").getAmount() : null);
                    }
                }

                nodeRepository.save(node);
            }

        } catch (Exception e) {
            logger.error("Eroare la sincronizarea nodurilor pentru clusterul: {}", cluster.getName(), e);
            throw new RuntimeException("Eroare la sincronizarea nodurilor", e);
        }
    }

    public NodeDto convertToDTO(Node node) {
        NodeDto dto = new NodeDto();
        dto.setId(node.getId());
        dto.setName(node.getName());
        dto.setStatus(node.getStatus());
        dto.setNodeInfo(node.getNodeInfo());
        dto.setKubeletVersion(node.getKubeletVersion());
        dto.setOperatingSystem(node.getOperatingSystem());
        dto.setArchitecture(node.getArchitecture());
        dto.setCpuCapacity(node.getCpuCapacity());
        dto.setMemoryCapacity(node.getMemoryCapacity());
        dto.setStorageCapacity(node.getStorageCapacity());
        dto.setCpuAllocatable(node.getCpuAllocatable());
        dto.setMemoryAllocatable(node.getMemoryAllocatable());
        dto.setStorageAllocatable(node.getStorageAllocatable());
        dto.setLabels(node.getLabels());
        dto.setCreatedAt(node.getCreatedAt());
        dto.setUpdatedAt(node.getUpdatedAt());
        return dto;
    }

    
}

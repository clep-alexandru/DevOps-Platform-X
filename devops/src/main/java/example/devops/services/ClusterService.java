package example.devops.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import io.fabric8.kubernetes.client.Config;
import io.fabric8.kubernetes.client.ConfigBuilder;
import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.kubernetes.client.KubernetesClientBuilder;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import example.devops.entity.Cluster;
import example.platform.ClusterDto;
import example.platform.NodeDto;
import example.platform.PodDto;
import example.devops.repository.ClusterRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class ClusterService {

    private static final Logger logger = LoggerFactory.getLogger(ClusterService.class);

    @Autowired
    private ClusterRepository clusterRepository;

    @Autowired
    private NodeService nodeService;

    @Autowired
    private PodService podService;

    public List<Cluster> getAllClusters() {
        return clusterRepository.findAll();
    }

    public Cluster getClusterByName(String name) {
        return clusterRepository.findByName(name).orElseThrow(() -> new RuntimeException("Clusterul nu a fost gasit pe baza numelui: " + name)); 
    }

    public Cluster getClusterById(UUID id) {
        return clusterRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Clusterul nu a fost gasit pe baza id-ului: " + id));
    }
    
    public Cluster createCluster(Cluster cluster) {
    Cluster saved = clusterRepository.saveAndFlush(cluster);
    initializeClusterMonitoring(saved.getId());            
    return saved;
}

    public Cluster updateCluster(UUID id, Cluster clusterDetails) {
        return clusterRepository.findById(id)
                .map(cluster -> {
                    cluster.setName(clusterDetails.getName());
                    cluster.setEndpoint(clusterDetails.getEndpoint());
                    cluster.setToken(clusterDetails.getToken());
                    cluster.setStatus(clusterDetails.getStatus());
                    cluster.setNodesList(clusterDetails.getNodesList());
                    cluster.setPodsList(clusterDetails.getPodsList());
                    return clusterRepository.save(cluster);
            })
                .orElseThrow(() -> new RuntimeException("Cluster negasit cu id-ul: " + id));
    }

    public void deleteCluster(UUID id) {
        clusterRepository.deleteById(id);
    }

    public void updateClusterStatus(UUID id, String status) {
        clusterRepository.findById(id).ifPresent(cluster -> {
            cluster.setStatus(status);
            clusterRepository.save(cluster);
        });
    }
       public List<UUID> getAllClusterIds() {
        return clusterRepository.findAllIds();
    }

    public List<ClusterDto> getAllClustersDto() {
        List<Cluster> clusters = clusterRepository.findAll();
        return clusters.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public Optional<ClusterDto> getClusterDtoById(UUID id) {
        Optional<Cluster> cluster = clusterRepository.findById(id);
        return cluster.map(this::convertToDTO);
    }

    public Optional<ClusterDto> getClusterDtoByName(String name) {
        Optional<Cluster> cluster = clusterRepository.findByName(name);
        return cluster.map(this::convertToDTO);
    }

    public ClusterDto createClusterFromDto(ClusterDto clusterDto) {
        Cluster cluster = convertToEntity(clusterDto);
        Cluster savedCluster = createCluster(cluster);
        return convertToDTO(savedCluster);
    }

    public Optional<ClusterDto> updateClusterFromDto(UUID id, ClusterDto clusterDto) {
        return clusterRepository.findById(id)
                .map(existingCluster -> {

                    if (clusterDto.getName() != null) {
                        existingCluster.setName(clusterDto.getName());
                    }
                    if (clusterDto.getEndpoint() != null) {
                        existingCluster.setEndpoint(clusterDto.getEndpoint());
                    }
                    if (clusterDto.getToken() != null) {
                        existingCluster.setToken(clusterDto.getToken());
                    }
                    if (clusterDto.getStatus() != null) {
                        existingCluster.setStatus(clusterDto.getStatus());
                    }
                    if (clusterDto.getCpuUsage() != null) {
                        existingCluster.setCpuUsage(clusterDto.getCpuUsage());
                    }
                    if (clusterDto.getMemoryUsage() != null) {
                        existingCluster.setMemoryUsage(clusterDto.getMemoryUsage());
                    }
                    if (clusterDto.getDiskUsage() != null) {
                        existingCluster.setDiskUsage(clusterDto.getDiskUsage());
                    }

                    Cluster savedCluster = clusterRepository.save(existingCluster);
                    return convertToDTO(savedCluster);
                });
    }

    public ClusterDto convertToDTO(Cluster cluster) {
        ClusterDto clusterDto = new ClusterDto();
        clusterDto.setId(cluster.getId());
        clusterDto.setName(cluster.getName());
        clusterDto.setEndpoint(cluster.getEndpoint());
        clusterDto.setToken(cluster.getToken());
        clusterDto.setStatus(cluster.getStatus());
        clusterDto.setCpuUsage(cluster.getCpuUsage());
        clusterDto.setMemoryUsage(cluster.getMemoryUsage());
        clusterDto.setDiskUsage(cluster.getDiskUsage());
        clusterDto.setCreatedAt(cluster.getCreatedAt());
        clusterDto.setUpdatedAt(cluster.getUpdatedAt());

        if (cluster.getNodesList() != null) {
            List<NodeDto> nodeDtos = cluster.getNodesList().stream()
                    .map(nodeService::convertToDTO)
                    .collect(Collectors.toList());
            clusterDto.setNodesList(nodeDtos);
        }

        if (cluster.getPodsList() != null) {
            List<PodDto> podDtos = cluster.getPodsList().stream()
                    .map(podService::convertToDTO)
                    .collect(Collectors.toList());
            clusterDto.setPodsList(podDtos);
        }

        return clusterDto;
    }

    public Cluster convertToEntity(ClusterDto clusterDto) {
        Cluster cluster = new Cluster();
        cluster.setId(clusterDto.getId());
        cluster.setName(clusterDto.getName());
        cluster.setEndpoint(clusterDto.getEndpoint());
        cluster.setToken(clusterDto.getToken());
        cluster.setStatus(clusterDto.getStatus());
        cluster.setCpuUsage(clusterDto.getCpuUsage());
        cluster.setMemoryUsage(clusterDto.getMemoryUsage());
        cluster.setDiskUsage(clusterDto.getDiskUsage());

        return cluster;
    }

  public void initializeClusterMonitoring(UUID clusterId) {
    try {
        new Thread(() -> {
            Cluster persisted = clusterRepository.findById(clusterId)
                .orElseThrow(() -> new RuntimeException("Cluster negasit: " + clusterId));

            updateClusterMetrics(persisted);
            persisted.setStatus("connected");
            clusterRepository.save(persisted);
        }).start();
    } catch (Exception e) {
        logger.error("Eroare la initializarea monitorizarii clusterului: {}", clusterId, e);
    }
}


    private void updateClusterMetrics(Cluster cluster) {
        try {
            KubernetesClient client = buildClient(cluster.getEndpoint(), cluster.getToken());

            nodeService.syncNodesFromKubernetes(cluster, client);
            podService.syncPodsFromKubernetes(cluster, client);

            cluster.setNodesList(nodeService.getNodesByClusterId(cluster.getId()));
            cluster.setPodsList(podService.getPodsByClusterId(cluster.getId()));

            clusterRepository.save(cluster);

        } catch (Exception e) {
            throw new RuntimeException("Eroare la update date cluster", e);
        }
    }

    private KubernetesClient buildClient(String endpoint, String token) {
        Config config = new ConfigBuilder()
                .withMasterUrl(endpoint)
                .withOauthToken(token)
                .withTrustCerts()
                .build();

        return new KubernetesClientBuilder().withConfig(config).build();
    }


}
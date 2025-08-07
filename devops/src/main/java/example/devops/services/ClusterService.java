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
import example.devops.repository.ClusterRepository;

import java.util.List;
import java.util.UUID;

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
        initializeClusterMonitoring(cluster);
        return clusterRepository.save(cluster);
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

    public ClusterDto convertToDTO(Cluster cluster) {
        ClusterDto clusterDto = new ClusterDto();
        clusterDto.setId(cluster.getId());
        clusterDto.setName(cluster.getName());
        clusterDto.setEndpoint(cluster.getEndpoint());
        clusterDto.setToken(cluster.getToken());
        clusterDto.setStatus(cluster.getStatus());
        clusterDto.setNodesList(cluster.getNodesList());
        clusterDto.setPodsList(cluster.getPodsList());
        clusterDto.setCpuUsage(cluster.getCpuUsage());
        clusterDto.setMemoryUsage(cluster.getMemoryUsage());
        clusterDto.setDiskUsage(cluster.getDiskUsage());
        return clusterDto;
    }

        public void initializeClusterMonitoring(Cluster cluster) {
    
            try {
                 new Thread(() -> {
                    updateClusterMetrics(cluster);
                    cluster.setStatus("connected");
                    clusterRepository.save(cluster);
                }).start();

            } catch (Exception e) {
                logger.error("Eroare la initializarea monitorizarii clusterului: {}", cluster.getName(), e);
            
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

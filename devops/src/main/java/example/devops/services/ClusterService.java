package example.devops.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import io.fabric8.kubernetes.api.model.Node;
import io.fabric8.kubernetes.api.model.Pod;
import io.fabric8.kubernetes.client.KubernetesClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import example.devops.entity.Cluster;
import example.devops.entity.Pipeline;
import example.platform.ClusterDto;
import example.devops.repository.ClusterRepository;

import java.util.List;
import java.util.UUID;
import java.time.LocalDateTime;

@Service
@Transactional
public class ClusterService {

    private static final Logger logger = LoggerFactory.getLogger(ClusterService.class);

    @Autowired
    private ClusterRepository clusterRepository;

    public List<Cluster> getAllClusters() {
        return clusterRepository.findAll();
    }

  public Cluster getClusterByName(String name) {
    return clusterRepository.findByName(name).orElseThrow(() -> new RuntimeException("Clusterul nu a fost gasit " + name));
}


}

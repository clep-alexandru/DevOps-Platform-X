package example.devops.controller;

import example.devops.entity.Cluster;
import example.platform.ClusterDto;
import example.devops.services.ClusterService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/clusters")
public class ClusterController {

    @Autowired
    private ClusterService clusterService;

    @GetMapping
    public List<ClusterDto> getAllClusters() {
        return clusterService.getAllClusters().stream()
                .map(clusterService::convertToDTO)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public ClusterDto getClusterById(@PathVariable UUID id) {
        return clusterService.convertToDTO(clusterService.getClusterById(id));
    }

    @GetMapping("/by-name/{name}")
    public ClusterDto getClusterByName(@PathVariable String name) {
        return clusterService.convertToDTO(clusterService.getClusterByName(name));
    }

    @PostMapping
    public Cluster createCluster(@RequestBody Cluster cluster) {
        return clusterService.createCluster(cluster);
    }

    @PutMapping("/{id}")
    public Cluster updateCluster(@PathVariable UUID id, @RequestBody Cluster updatedCluster) {
        return clusterService.updateCluster(id, updatedCluster);
    }

    @DeleteMapping("/{id}")
    public void deleteCluster(@PathVariable UUID id) {
        clusterService.deleteCluster(id);
    }

    @PatchMapping("/{id}/status")
    public void updateStatus(@PathVariable UUID id, @RequestParam String status) {
        clusterService.updateClusterStatus(id, status);
    }
}

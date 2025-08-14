package example.devops.controller;

import example.devops.services.ClusterHealthService;
import example.platform.ClusterHealthDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/health")
@CrossOrigin(origins = "*")
public class HealthController {

    @Autowired
    private ClusterHealthService clusterHealthService;

    @GetMapping("/cluster/{clusterId}")
    public ResponseEntity<ClusterHealthDto> getClusterHealth(@PathVariable UUID clusterId) {
        ClusterHealthDto health = clusterHealthService.calculateClusterHealth(clusterId);
        return ResponseEntity.ok(health);
    }

    @GetMapping("/clusters/all")
    public ResponseEntity<List<ClusterHealthDto>> getAllClustersHealth() {
        List<ClusterHealthDto> healthList = clusterHealthService.getAllClustersHealth();
        return ResponseEntity.ok(healthList);
    }

    @PostMapping("/refresh/{clusterId}")
    public ResponseEntity<ClusterHealthDto> refreshClusterHealth(@PathVariable UUID clusterId) {
        ClusterHealthDto health = clusterHealthService.calculateClusterHealth(clusterId);
        return ResponseEntity.ok(health);
    }
}
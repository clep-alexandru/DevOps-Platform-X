package example.devops.controller;

import example.platform.ClusterDto;
import example.devops.services.ClusterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/clusters")
@CrossOrigin(origins = "*")
public class ClusterController {

    @Autowired
    private ClusterService clusterService;

    @GetMapping
    public ResponseEntity<List<ClusterDto>> getAllClusters() {
        try {
            List<ClusterDto> clusters = clusterService.getAllClustersDto();
            return ResponseEntity.ok(clusters);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClusterDto> getClusterById(@PathVariable UUID id) {
        try {
            // Folosim metoda care returnează DTO
            Optional<ClusterDto> cluster = clusterService.getClusterDtoById(id);
            
            if (cluster.isPresent()) {
                return ResponseEntity.ok(cluster.get());
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<ClusterDto> getClusterByName(@PathVariable String name) {
        try {
            Optional<ClusterDto> cluster = clusterService.getClusterDtoByName(name);
            
            if (cluster.isPresent()) {
                return ResponseEntity.ok(cluster.get());
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping
    public ResponseEntity<ClusterDto> createCluster(@Valid @RequestBody ClusterDto clusterDto) {
        try {
            ClusterDto createdCluster = clusterService.createClusterFromDto(clusterDto);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdCluster);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClusterDto> updateCluster(
            @PathVariable UUID id, 
            @Valid @RequestBody ClusterDto clusterDto) {
        
        try {
            Optional<ClusterDto> updatedCluster = clusterService.updateClusterFromDto(id, clusterDto);
            
            if (updatedCluster.isPresent()) {
                return ResponseEntity.ok(updatedCluster.get());
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCluster(@PathVariable UUID id) {
        try {
            Optional<ClusterDto> cluster = clusterService.getClusterDtoById(id);
            
            if (cluster.isPresent()) {
                clusterService.deleteCluster(id);
                return ResponseEntity.noContent().build();
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Void> updateClusterStatus(
            @PathVariable UUID id, 
            @RequestParam String status) {
        
        try {
            clusterService.updateClusterStatus(id, status);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
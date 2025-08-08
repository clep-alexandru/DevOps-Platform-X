// src/main/java/example/devops/api/PodsController.java
package example.devops.controller;

import example.platform.PodDto;
import example.platform.ClusterDto;
import example.devops.services.ClusterService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class PodsController {

    private final ClusterService clusterService;

    public PodsController(ClusterService clusterService) {
        this.clusterService = clusterService;
    }

    @GetMapping("/pods")
    public List<PodDto> listAllPods() {
        return clusterService.getAllClustersDto().stream()
            .flatMap(c -> c.getPodsList() != null ? c.getPodsList().stream() : Stream.<PodDto>empty())
            .collect(Collectors.toList());
    }

    @GetMapping("/clusters/{clusterId}/pods")
    public List<PodDto> listPodsByCluster(@PathVariable UUID clusterId) {
        ClusterDto cluster = clusterService.getClusterDtoById(clusterId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Clusterul nu a fost gasit"));
        return Optional.ofNullable(cluster.getPodsList()).orElseGet(List::of);
    }

    @GetMapping("/nodes/{nodeId}/pods")
    public List<PodDto> listPodsByNode(@PathVariable UUID nodeId) {
        return clusterService.getAllClustersDto().stream()
            .flatMap(c -> c.getPodsList() != null ? c.getPodsList().stream() : Stream.<PodDto>empty())
            .filter(p -> nodeId.equals(p.getNodeId()))
            .collect(Collectors.toList());
    }
}

// src/main/java/example/devops/api/NodesController.java
package example.devops.controller;

import example.platform.NodeDto;
import example.platform.ClusterDto;
import example.devops.services.ClusterService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@RestController
@RequestMapping("/api")
public class NodesController {

    private final ClusterService clusterService;

    public NodesController(ClusterService clusterService) {
        this.clusterService = clusterService;
    }

    @GetMapping("/nodes")
    public List<NodeDto> listAllNodes() {
        return clusterService.getAllClustersDto().stream()
            .flatMap(c -> c.getNodesList() != null ? c.getNodesList().stream() : Stream.<NodeDto>empty())
            .collect(Collectors.toList());
    }

    @GetMapping("/clusters/{clusterId}/nodes")
    public List<NodeDto> listNodesByCluster(@PathVariable UUID clusterId) {
        ClusterDto cluster = clusterService.getClusterDtoById(clusterId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Clusterul nu a fost gasit"));
        return Optional.ofNullable(cluster.getNodesList()).orElseGet(List::of);
    }
}

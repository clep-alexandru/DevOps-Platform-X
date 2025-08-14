package example.devops.controller;

import example.platform.PodDto;
import example.platform.ClusterDto;
import example.devops.entity.Cluster;
import example.devops.services.ClusterService;
import example.devops.services.PodService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@RestController
@RequestMapping("/api")
public class PodsController {

    private final ClusterService clusterService;
    private final PodService podService;



    public PodsController(ClusterService clusterService, PodService podService) {
        this.clusterService = clusterService;
        this.podService = podService;
    }
    
    @GetMapping("/pods")
    public List<PodDto> listAllPods() {
        return clusterService.getAllClustersDto().stream()
            .flatMap(c -> c.getPodsList() != null ? c.getPodsList().stream() : Stream.<PodDto>empty())
            .collect(Collectors.toList());
    }
    
@DeleteMapping("/clusters/{clusterId}/namespaces/{namespace}/pods/{podName}")
public String deletePodByName(
        @PathVariable UUID clusterId,
        @PathVariable String namespace,
        @PathVariable String podName) {

    Cluster cluster = clusterService.getClusterById(clusterId);
    boolean ok = podService.DeletePod(cluster, namespace, podName);
    if (ok) {
        return "Pod " + podName + " din namespace " + namespace + " a fost sters.";
    }
    throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Pod-ul nu a fost gasit sau nu a putut fi sters");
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

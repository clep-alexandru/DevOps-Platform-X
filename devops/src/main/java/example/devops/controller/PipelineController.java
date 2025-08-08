package example.devops.controller;

import example.platform.PipelineDto;
import example.devops.entity.PipelineStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;


@RestController
@RequestMapping("/api/pipelines")
@CrossOrigin(origins = "http://localhost:5173") 
public class PipelineController {

    private final CopyOnWriteArrayList<PipelineDto> store = new CopyOnWriteArrayList<>();

    public PipelineController() {
        PipelineDto p1 = new PipelineDto();
        p1.setId(UUID.randomUUID());
        p1.setName("build-app");
        p1.setStatus(PipelineStatus.ACTIVE);
        p1.setClusterName("dev-cluster");
      
        PipelineDto p2 = new PipelineDto();
        p2.setId(UUID.randomUUID());
        p2.setName("deploy-canary");
        p2.setStatus(PipelineStatus.INACTIVE);
        p2.setClusterName("staging-cluster");
      

        PipelineDto p3 = new PipelineDto();
        p3.setId(UUID.randomUUID());
        p3.setName("security-scan");
        p3.setStatus(PipelineStatus.ACTIVE);
        p3.setClusterName("prod-cluster");


        store.add(p1);
        store.add(p2);
        store.add(p3);
    }

    @GetMapping
    public List<PipelineDto> list(
            @RequestParam(required = false) String clusterName,
            @RequestParam(required = false) PipelineStatus status
    ) {
        return store.stream()
                .filter(p -> clusterName == null || p.getClusterName() != null && p.getClusterName().equalsIgnoreCase(clusterName))
                .filter(p -> status == null || p.getStatus() == status)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public PipelineDto byId(@PathVariable UUID id) {
        return store.stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Pipeline not found: " + id));
    }

    @PostMapping
    public PipelineDto create(@RequestBody PipelineDto body) {
        PipelineDto dto = new PipelineDto();
        dto.setId(body.getId() != null ? body.getId() : UUID.randomUUID());
        dto.setName(body.getName());
        dto.setClusterName(body.getClusterName());
        dto.setStatus(body.getStatus() != null ? body.getStatus() : PipelineStatus.ACTIVE);

        store.add(dto);
        return dto;
    }

    @PatchMapping("/{id}/status")
    public PipelineDto updateStatus(@PathVariable UUID id,
                                    @RequestParam PipelineStatus status) {
        PipelineDto dto = byId(id);
        dto.setStatus(status);
        return dto;
    }
}

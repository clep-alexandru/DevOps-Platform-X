package example.platform;

import jakarta.validation.constraints.NotBlank;
import example.devops.entity.Cluster;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class ClusterDto {

    private UUID id;

    @NotBlank(message = "Endpoint-ul nu poate fi gol")
    private String endpoint;

    @NotBlank(message = "Numele nu poate fi gol")
    private String name;

    private String status;
    
    private List<NodeDto> nodesList;
    private List<PodDto> podsList;
    
    private Integer cpuUsage;
    private String token;
    private Integer memoryUsage;
    private Integer diskUsage;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<PipelineDto> pipelines;

    public ClusterDto() {}
    
    public ClusterDto(String name, String endpoint) {
        this.name = name;
        this.endpoint = endpoint;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id;}

    public String getName() { return name; }
    public void setName(String name) { this.name = name;}

    public String getEndpoint() { return endpoint; }
    public void setEndpoint(String endpoint) { this.endpoint = endpoint; }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    
    public String getStatus() { return status;}
    public void setStatus(String status) { this.status = status;}

    public List<NodeDto> getNodesList() { return nodesList; }
    public void setNodesList(List<NodeDto> nodes) { this.nodesList = nodes; }

    public List<PodDto> getPodsList() { return podsList; }
    public void setPodsList(List<PodDto> pods) { this.podsList = pods; }

    public Integer getCpuUsage() { return cpuUsage; }
    public void setCpuUsage(Integer cpuUsage) { this.cpuUsage = cpuUsage; }

    public Integer getMemoryUsage() { return memoryUsage; }
    public void setMemoryUsage(Integer memoryUsage) { this.memoryUsage = memoryUsage; }

    public Integer getDiskUsage() { return diskUsage; }
    public void setDiskUsage(Integer diskUsage) { this.diskUsage = diskUsage; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    
    public List<PipelineDto> getPipelines() { return pipelines; }
    public void setPipelines(List<PipelineDto> pipelines) { this.pipelines = pipelines; }

   public static ClusterDto fromEntity(Cluster cluster) {
    if (cluster == null) return null;
    ClusterDto dto = new ClusterDto();
    dto.setId(cluster.getId());
    dto.setName(cluster.getName());
    dto.setEndpoint(cluster.getEndpoint());
    dto.setStatus(cluster.getStatus());
    dto.setCpuUsage(cluster.getCpuUsage());
    dto.setMemoryUsage(cluster.getMemoryUsage());
    dto.setDiskUsage(cluster.getDiskUsage());
    dto.setToken(cluster.getToken());
    dto.setCreatedAt(cluster.getCreatedAt());
    dto.setUpdatedAt(cluster.getUpdatedAt());
    // NU setăm pipelines/nodesList/podsList aici ca să nu declanșăm LazyInitializationException
    return dto;
}

}
package  example.platform;

import java.time.LocalDateTime;
import jakarta.validation.constraints.NotBlank;
import java.util.UUID;

import example.devops.entity.PipelineStatus;

public class PipelineDto{
    private UUID id;

    @NotBlank(message = "Numele nu poate fi gol")
    private String name;

    private PipelineStatus status;
    private String clusterName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public PipelineDto() {}   

 
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public PipelineStatus getStatus() { return status; }
    public void setStatus(PipelineStatus status) { this.status = status; }

    public String getClusterName() { return clusterName; }
    public void setClusterName(String clusterName) { this.clusterName = clusterName; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public void setCreatedAt(LocalDateTime createdAt) {
    this.createdAt = createdAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
    this.updatedAt = updatedAt;
    }

}
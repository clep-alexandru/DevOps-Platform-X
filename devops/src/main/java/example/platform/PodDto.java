package example.platform;

import java.util.UUID;
import java.time.LocalDateTime;
import java.util.Map;
import jakarta.validation.constraints.NotBlank;

public class PodDto {
    
    private UUID id;

    @NotBlank(message = "Numele nu poate sa fie gol!")
    private String name;

    private String namespace;
    private String phase; // Pending, Running, etc.
    private String status; 
    private String podIP;
    private String hostIP;
    private Integer restartCount;
    private String nodeName;
    private Map<String, String> labels;
    private LocalDateTime updatedAt;
    private LocalDateTime createdAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getNamespace() { return namespace; }
    public void setNamespace(String namespace) { this.namespace = namespace; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public String getPhase() { return phase; }
    public void setPhase(String phase) { this.phase = phase; }
    
    public String getPodIP() { return podIP; }
    public void setPodIP(String podIP) { this.podIP = podIP; }
    
    public String getHostIP() { return hostIP; }
    public void setHostIP(String hostIP) { this.hostIP = hostIP; }
    
    public Integer getRestartCount() { return restartCount; }
    public void setRestartCount(Integer restartCount) { this.restartCount = restartCount; }
    
    public Map<String, String> getLabels() { return labels; }
    public void setLabels(Map<String, String> labels) { this.labels = labels; }
    
    public String getNodeName() { return nodeName; }
    public void setNodeName(String nodeName) { this.nodeName = nodeName; }
        
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

}


    

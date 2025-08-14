package example.devops.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonManagedReference;

@Entity
@Table(name = "clusters")
public class Cluster {

    @Id
    @GeneratedValue
    @Column(columnDefinition = "BINARY(16)")
    private UUID id;

    @NotBlank
    private String endpoint;

    @NotBlank
    @Column(nullable = false, unique = true)
    private String name;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String token;

    private String status;
    private Integer cpuUsage;
    private Integer memoryUsage;
    private Integer diskUsage;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "cluster", cascade = CascadeType.ALL)
    private List<Pipeline> pipelines;

    @OneToMany(mappedBy = "cluster", cascade = CascadeType.ALL)
    @JsonManagedReference
    private List<Node> nodesList;

    @OneToMany(mappedBy = "cluster", cascade = CascadeType.ALL)
    private List<Pod> podsList;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Cluster() {
        
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id;}

    public String getName() { return name; }
    public void setName(String name) { this.name = name;}

    public String getStatus() { return status;}
    public void setStatus(String status) { this.status = status;}

    public String getEndpoint() { return endpoint; }
    public void setEndpoint(String endpoint) { this.endpoint = endpoint; }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public Integer getCpuUsage() { return cpuUsage; }
    public void setCpuUsage(Integer cpuUsage) { this.cpuUsage = cpuUsage; }

    public Integer getMemoryUsage() { return memoryUsage; }
    public void setMemoryUsage(Integer memoryUsage) { this.memoryUsage = memoryUsage; }

    public Integer getDiskUsage() { return diskUsage; }
    public void setDiskUsage(Integer diskUsage) { this.diskUsage = diskUsage; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    
    public List<Pipeline> getPipelines() { return pipelines; }
    public void setPipelines(List<Pipeline> pipelines) { this.pipelines = pipelines; }

    public List<Node> getNodesList() { return nodesList;}
    public void setNodesList(List<Node> nodesList) { this.nodesList = nodesList;}

    public List<Pod> getPodsList() { return podsList; }
    public void setPodsList(List<Pod> podsList) { this.podsList = podsList; }

}
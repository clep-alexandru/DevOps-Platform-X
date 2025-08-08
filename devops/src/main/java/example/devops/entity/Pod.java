package example.devops.entity;

import jakarta.persistence.*;
import java.util.UUID;
import java.time.LocalDateTime;
import java.util.Map;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "pods")
public class Pod {
    
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;
    
    private String name;
    private String namespace;
    private String phase;
    private String status;
    private String podIP;
    private String hostIP;
    private Integer restartCount;
    
    @ElementCollection
    @CollectionTable(name = "pod_labels", joinColumns = @JoinColumn(name = "pod_id"))
    @MapKeyColumn(name = "label_key")
    @Column(name = "label_value")
    private Map<String, String> labels;
    
    // Evităm recursivitatea cu @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cluster_id")
    @JsonIgnore
    private Cluster cluster;
    
    // Evităm recursivitatea cu @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "node_id")
    @JsonIgnore
    private Node node;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    public Pod() {}
    
    // Getters și setters...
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

    public Cluster getCluster() { return cluster; }
    public void setCluster(Cluster cluster) { this.cluster = cluster; }
        
    public Node getNode() { return node; }
    public void setNode(Node node) { this.node = node; }
         
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
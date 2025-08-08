package example.devops.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "nodes")
public class Node {
    
    @Id
    @GeneratedValue
    private UUID id;
    
    @Column(nullable = false)
    private String name;
    
    private String status;
    private String nodeInfo;
    private String kubeletVersion;
    private String operatingSystem;
    private String architecture;
    
    @Column(name = "cpu_capacity")
    private String cpuCapacity;
    
    @Column(name = "memory_capacity")
    private String memoryCapacity;
    
    @Column(name = "storage_capacity")
    private String storageCapacity;
    
    @Column(name = "cpu_allocatable")
    private String cpuAllocatable;
    
    @Column(name = "memory_allocatable")
    private String memoryAllocatable;
    
    @Column(name = "storage_allocatable")
    private String storageAllocatable;
    
    @ElementCollection
    @CollectionTable(name = "node_labels", joinColumns = @JoinColumn(name = "node_id"))
    @MapKeyColumn(name = "label_key")
    @Column(name = "label_value")
    private Map<String, String> labels;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cluster_id")
    @JsonIgnore
    private Cluster cluster;
    
    @OneToMany(mappedBy = "node", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Pod> pods;
    
    @Column(name = "created_at")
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
    
    public Node() {}
    
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public String getNodeInfo() { return nodeInfo; }
    public void setNodeInfo(String nodeInfo) { this.nodeInfo = nodeInfo; }
    
    public String getKubeletVersion() { return kubeletVersion; }
    public void setKubeletVersion(String kubeletVersion) { this.kubeletVersion = kubeletVersion; }
    
    public String getOperatingSystem() { return operatingSystem; }
    public void setOperatingSystem(String operatingSystem) { this.operatingSystem = operatingSystem; }
    
    public String getArchitecture() { return architecture; }
    public void setArchitecture(String architecture) { this.architecture = architecture; }
        
    public String getCpuCapacity() { return cpuCapacity; }
    public void setCpuCapacity(String cpuCapacity) { this.cpuCapacity = cpuCapacity; }
    
    public String getMemoryCapacity() { return memoryCapacity; }
    public void setMemoryCapacity(String memoryCapacity) { this.memoryCapacity = memoryCapacity; }
    
    public String getStorageCapacity() { return storageCapacity; }
    public void setStorageCapacity(String storageCapacity) { this.storageCapacity = storageCapacity; }
    
    public String getCpuAllocatable() { return cpuAllocatable; }
    public void setCpuAllocatable(String cpuAllocatable) { this.cpuAllocatable = cpuAllocatable; }
    
    public String getMemoryAllocatable() { return memoryAllocatable; }
    public void setMemoryAllocatable(String memoryAllocatable) { this.memoryAllocatable = memoryAllocatable; }
    
    public String getStorageAllocatable() { return storageAllocatable; }
    public void setStorageAllocatable(String storageAllocatable) { this.storageAllocatable = storageAllocatable; }
    
    public Map<String, String> getLabels() { return labels; }
    public void setLabels(Map<String, String> labels) { this.labels = labels; }

    public Cluster getCluster() { return cluster; }
    public void setCluster(Cluster cluster) { this.cluster = cluster; }
    
    public List<Pod> getPods() { return pods; }
    public void setPods(List<Pod> pods) { this.pods = pods; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
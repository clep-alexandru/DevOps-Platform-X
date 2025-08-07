package example.platform;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util. UUID;

public class NodeDto {
    private UUID id;
    private String name;
    private String status;
    private String nodeInfo;
    private String kubeletVersion;
    private String operatingSystem;
    private String architecture;
    private String cpuCapacity;
    private String memoryCapacity;
    private String storageCapacity;
    private String cpuAllocatable;
    private String memoryAllocatable;
    private String storageAllocatable;
    private Map<String, String> labels;
    private List<PodDto> pods;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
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
    public void setArchitecture(String architecture) { this.architecture = architecture;}
    
    public String getCpuCapacity() { return cpuCapacity; }
    public void setCpuCapacity(String cpuCapacity) { this.cpuCapacity= cpuCapacity; }

    public String getMemoryCapacity() {return memoryCapacity;}
    public void setMemoryCapacity(String memoryCapacity) { this.memoryCapacity = memoryCapacity;}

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

public List<PodDto> getPods() { return pods; }
public void setPods(List<PodDto> pods) { this.pods = pods; }

public LocalDateTime getCreatedAt() { return createdAt; }
public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

public LocalDateTime getUpdatedAt() { return updatedAt; }
public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }


}

package example.platform;

import example.devops.entity.MetricType;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

public class RealtimeMetricDto {
    private UUID id;
    private ClusterDto cluster;  
    private UUID nodeId;
    private UUID podId;
    private MetricType type;
    private Double value;
    private String unit;
    private Map<String, String> labels;
    private LocalDateTime timestamp;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public ClusterDto getCluster() { return cluster; }
    public void setCluster(ClusterDto cluster) { this.cluster = cluster; } 

    public UUID getNodeId() { return nodeId; }
    public void setNodeId(UUID nodeId) { this.nodeId = nodeId; }

    public UUID getPodId() { return podId; }
    public void setPodId(UUID podId) { this.podId = podId; }

    public MetricType getType() { return type; }
    public void setType(MetricType type) { this.type = type; }

    public Double getValue() { return value; }
    public void setValue(Double value) { this.value = value; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public Map<String, String> getLabels() { return labels; }
    public void setLabels(Map<String, String> labels) { this.labels = labels; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}

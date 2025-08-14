package example.platform;

import example.devops.entity.AlertSeverity;
import example.devops.entity.MetricType;
import java.time.LocalDateTime;
import java.util.UUID;

public class AlertDto {
    private UUID id;
    private UUID clusterId;
    private UUID nodeId;
    private UUID podId;
    private AlertSeverity severity;
    private String message;
    private String description;
    private MetricType metricType;
    private Double thresholdValue;
    private Double actualValue;
    private Boolean resolved;
    private LocalDateTime triggeredAt;
    private LocalDateTime resolvedAt;
    private String clusterName;
    private String nodeName;
    private String podName;
    private String severityColor;

    public AlertDto() {}

    public AlertDto(UUID clusterId, AlertSeverity severity, String message) {
        this.clusterId = clusterId;
        this.severity = severity;
        this.message = message;
        this.triggeredAt = LocalDateTime.now();
        this.resolved = false;
        this.severityColor = getSeverityColor(severity);
    }

    private String getSeverityColor(AlertSeverity severity) {
        switch (severity) {
            case INFO: return "#3B82F6"; // Blue
            case WARNING: return "#F59E0B"; // Yellow
            case CRITICAL: return "#EF4444"; // Red
            case FATAL: return "#7C2D12"; // Dark Red
            default: return "#6B7280"; // Gray
        }
    }
    
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    
    public UUID getClusterId() { return clusterId; }
    public void setClusterId(UUID clusterId) { this.clusterId = clusterId; }
    
    public UUID getNodeId() { return nodeId; }
    public void setNodeId(UUID nodeId) { this.nodeId = nodeId; }
    
    public UUID getPodId() { return podId; }
    public void setPodId(UUID podId) { this.podId = podId; }
    
    public AlertSeverity getSeverity() { return severity; }
    public void setSeverity(AlertSeverity severity) { 
        this.severity = severity;
        this.severityColor = getSeverityColor(severity);
    }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public MetricType getMetricType() { return metricType; }
    public void setMetricType(MetricType metricType) { this.metricType = metricType; }
    
    public Double getThresholdValue() { return thresholdValue; }
    public void setThresholdValue(Double thresholdValue) { this.thresholdValue = thresholdValue; }
    
    public Double getActualValue() { return actualValue; }
    public void setActualValue(Double actualValue) { this.actualValue = actualValue; }
    
    public Boolean getResolved() { return resolved; }
    public void setResolved(Boolean resolved) { this.resolved = resolved; }
    
    public LocalDateTime getTriggeredAt() { return triggeredAt; }
    public void setTriggeredAt(LocalDateTime triggeredAt) { this.triggeredAt = triggeredAt; }
    
    public LocalDateTime getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(LocalDateTime resolvedAt) { this.resolvedAt = resolvedAt; }
    
    public String getClusterName() { return clusterName; }
    public void setClusterName(String clusterName) { this.clusterName = clusterName; }
    
    public String getNodeName() { return nodeName; }
    public void setNodeName(String nodeName) { this.nodeName = nodeName; }
    
    public String getPodName() { return podName; }
    public void setPodName(String podName) { this.podName = podName; }
    
    public String getSeverityColor() { return severityColor; }
    public void setSeverityColor(String severityColor) { this.severityColor = severityColor; }
    
}

package example.devops.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "alerts")
public class Alert {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "cluster_id", nullable = false)
    private UUID clusterId;

    @Column(name = "node_id")
    private UUID nodeId;

    @Column(name = "pod_id")
    private UUID podId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AlertSeverity severity;

    @Column(nullable = false, length = 500)
    private String message;

    @Column(length = 1000)
    private String description;

    @Column(name = "metric_type")
    @Enumerated(EnumType.STRING)
    private MetricType metricType;
    
    @Column(name = "threshold_value")
    private Double thresholdValue;
    
    @Column(name = "actual_value")
    private Double actualValue;
    
    @Column(name = "is_resolved", nullable = false)
    private Boolean resolved = false;
    
    @Column(name = "triggered_at", nullable = false)
    private LocalDateTime triggeredAt;
    
    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @PrePersist
    protected void onCreate() {
        if (triggeredAt == null) {
            triggeredAt = LocalDateTime.now();
        }
    }

    public Alert() {}
    
    public Alert(UUID clusterId, AlertSeverity severity, String message, MetricType metricType, Double thresholdValue, Double actualValue) {
        this.clusterId = clusterId;
        this.severity = severity;
        this.message = message;
        this.metricType = metricType;
        this.thresholdValue = thresholdValue;
        this.actualValue = actualValue;
        this.triggeredAt = LocalDateTime.now();
        this.resolved = false;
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
    public void setSeverity(AlertSeverity severity) { this.severity = severity; }
    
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
    public void setResolved(Boolean resolved) {
        this.resolved = resolved;
        if (resolved && resolvedAt == null) {
            this.resolvedAt = LocalDateTime.now();
    }
}
}

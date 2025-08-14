package example.devops.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Map;
import org.hibernate.annotations.CreationTimestamp;
import java.util.UUID;

@Entity
@Table(name = "metrics")
public class Metric {

    @Id
    @GeneratedValue
    @Column(columnDefinition = "BINARY(16)")
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "cluster_id", nullable = false, columnDefinition = "BINARY(16)")
    private Cluster cluster;

    @Column(name = "node_id", columnDefinition = "BINARY(16)")
    private UUID nodeId;

    @Column(name = "pod_id", columnDefinition = "BINARY(16)")
    private UUID podId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MetricType type;

    @Column(nullable = false)
    private Double value;

    @Column(name = "unit")
    private String unit;

    @ElementCollection
    @CollectionTable(name = "metric_labels", joinColumns = @JoinColumn(name = "metric_id"))
    @MapKeyColumn(name = "label_key")
    @Column(name = "label_value")
    private Map<String, String> labels;

    @CreationTimestamp
    @Column(name = "metric_timestamp", nullable = false, updatable = false)
    private LocalDateTime timestamp;

    public Metric() {}

    public Metric(Cluster cluster, MetricType type, Double value, String unit) {
        this.cluster = cluster;
        this.type = type;
        this.value = value;
        this.unit = unit;
        this.timestamp = LocalDateTime.now();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public Cluster getCluster() { return cluster; }
    public void setCluster(Cluster cluster) { this.cluster = cluster; }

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

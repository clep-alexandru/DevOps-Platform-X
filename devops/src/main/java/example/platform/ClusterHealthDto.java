package example.platform;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class ClusterHealthDto {
    private UUID clusterId;
    private String clusterName;
    private String healthStatus;
    private Double healthScore; 
    private Integer totalNodes;
    private Integer healthyNodes;
    private Integer totalPods;
    private Integer runningPods;
    private Double avgCpuUsage;
    private Double avgMemoryUsage;
    private Double avgDiskUsage;
    private Integer activeAlerts;
    private Integer criticalAlerts;
    private LocalDateTime lastUpdated;
    private List<RealtimeMetricDto> recentMetrics;
    private String statusColor;

    public ClusterHealthDto() {}

    public ClusterHealthDto(UUID clusterId, String clusterName) {
        this.clusterId = clusterId;
        this.clusterName = clusterName;
        this.lastUpdated = LocalDateTime.now();
    }

    public void calculateHealthStatus() {
        if (healthScore == null) {
            this.healthStatus = "UNKNOWN";
            this.statusColor = "#6B7280";
            return;
        }
        
        if (healthScore >= 80) {
            this.healthStatus = "HEALTHY";
            this.statusColor = "#10B981";
        } else if (healthScore >= 60) {
            this.healthStatus = "WARNING";
            this.statusColor = "#F59E0B";
        } else {
            this.healthStatus = "CRITICAL";
            this.statusColor = "#EF4444";
        }
    }

    public UUID getClusterId() { return clusterId; }
    public void setClusterId(UUID clusterId) { this.clusterId = clusterId; }
    
    public String getClusterName() { return clusterName; }
    public void setClusterName(String clusterName) { this.clusterName = clusterName; }
    
    public String getHealthStatus() { return healthStatus; }
    public void setHealthStatus(String healthStatus) { this.healthStatus = healthStatus; }
    
    public Double getHealthScore() { return healthScore; }
    public void setHealthScore(Double healthScore) { 
        this.healthScore = healthScore;
        calculateHealthStatus();
    }
    
    public Integer getTotalNodes() { return totalNodes; }
    public void setTotalNodes(Integer totalNodes) { this.totalNodes = totalNodes; }
    
    public Integer getHealthyNodes() { return healthyNodes; }
    public void setHealthyNodes(Integer healthyNodes) { this.healthyNodes = healthyNodes; }
    
    public Integer getTotalPods() { return totalPods; }
    public void setTotalPods(Integer totalPods) { this.totalPods = totalPods; }
    
    public Integer getRunningPods() { return runningPods; }
    public void setRunningPods(Integer runningPods) { this.runningPods = runningPods; }
    
    public Double getAvgCpuUsage() { return avgCpuUsage; }
    public void setAvgCpuUsage(Double avgCpuUsage) { this.avgCpuUsage = avgCpuUsage; }
    
    public Double getAvgMemoryUsage() { return avgMemoryUsage; }
    public void setAvgMemoryUsage(Double avgMemoryUsage) { this.avgMemoryUsage = avgMemoryUsage; }
    
    public Double getAvgDiskUsage() { return avgDiskUsage; }
    public void setAvgDiskUsage(Double avgDiskUsage) { this.avgDiskUsage = avgDiskUsage; }
    
    public Integer getActiveAlerts() { return activeAlerts; }
    public void setActiveAlerts(Integer activeAlerts) { this.activeAlerts = activeAlerts; }
    
    public Integer getCriticalAlerts() { return criticalAlerts; }
    public void setCriticalAlerts(Integer criticalAlerts) { this.criticalAlerts = criticalAlerts; }
    
    public LocalDateTime getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(LocalDateTime lastUpdated) { this.lastUpdated = lastUpdated; }
    
    public List<RealtimeMetricDto> getRecentMetrics() { return recentMetrics; }
    public void setRecentMetrics(List<RealtimeMetricDto> recentMetrics) { this.recentMetrics = recentMetrics; }
    
    public String getStatusColor() { return statusColor; }
    public void setStatusColor(String statusColor) { this.statusColor = statusColor; }
     
}

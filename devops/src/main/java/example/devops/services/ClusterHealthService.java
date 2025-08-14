package example.devops.services;

import example.devops.entity.MetricType;
import example.platform.ClusterDto;
import example.platform.ClusterHealthDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ClusterHealthService {
    
    @Autowired
    private ClusterService clusterService;
    
    @Autowired
    private MetricService metricService;
    
    @Autowired
    private AlertService alertService;
    
    @Autowired
    private NodeService nodeService;
    
    @Autowired
    private PodService podService;
    
    @Autowired
    private RealtimeDashboardService realtimeDashboardService;
    
    public ClusterHealthDto calculateClusterHealth(UUID clusterId) {
        ClusterDto cluster = clusterService.getClusterDtoById(clusterId)
                .orElseThrow(() -> new RuntimeException("Cluster not found: " + clusterId));
        
        ClusterHealthDto health = new ClusterHealthDto(clusterId, cluster.getName());
        
        health.setTotalNodes(nodeService.getNodeCountByCluster(clusterId));
        health.setHealthyNodes(getHealthyNodeCount(clusterId));
        health.setTotalPods(podService.getPodCountByCluster(clusterId));
        health.setRunningPods(getRunningPodCount(clusterId));
        
        health.setAvgCpuUsage(metricService.getAverageMetric(clusterId, MetricType.CPU_USAGE, 15));
        health.setAvgMemoryUsage(metricService.getAverageMetric(clusterId, MetricType.MEMORY_USAGE, 15));
        health.setAvgDiskUsage(metricService.getAverageMetric(clusterId, MetricType.DISK_USAGE, 15));
        
        health.setActiveAlerts(Math.toIntExact(alertService.getActiveAlertsCount(clusterId)));
        health.setCriticalAlerts(Math.toIntExact(alertService.getCriticalAlertsCount(clusterId)));
        
        health.setRecentMetrics(metricService.getRecentMetrics(clusterId, 30));
        
        health.setHealthScore(calculateHealthScore(health));
        health.setLastUpdated(LocalDateTime.now());
        
        realtimeDashboardService.broadcastClusterHealth(health);
        
        return health;
    }
    
    public List<ClusterHealthDto> getAllClustersHealth() {
        return clusterService.getAllClustersDto().stream()
                .map(cluster -> calculateClusterHealth(cluster.getId()))
                .toList();
    }
    
    private Double calculateHealthScore(ClusterHealthDto health) {
        double score = 100.0;
        
        if (health.getTotalNodes() > 0) {
            double nodeHealthRatio = (double) health.getHealthyNodes() / health.getTotalNodes();
            score -= (1.0 - nodeHealthRatio) * 30;
        }
        
        if (health.getTotalPods() > 0) {
            double podHealthRatio = (double) health.getRunningPods() / health.getTotalPods();
            score -= (1.0 - podHealthRatio) * 25;
        }
        
        if (health.getAvgCpuUsage() != null && health.getAvgCpuUsage() > 80) {
            score -= (health.getAvgCpuUsage() - 80) / 20 * 10;
        }
        if (health.getAvgMemoryUsage() != null && health.getAvgMemoryUsage() > 80) {
            score -= (health.getAvgMemoryUsage() - 80) / 20 * 10;
        }
        if (health.getAvgDiskUsage() != null && health.getAvgDiskUsage() > 80) {
            score -= (health.getAvgDiskUsage() - 80) / 20 * 10;
        }
        
        if (health.getCriticalAlerts() > 0) {
            score -= Math.min(health.getCriticalAlerts() * 5, 15);
        }
        
        return Math.max(0.0, Math.min(100.0, score));
    }
    
    private Integer getHealthyNodeCount(UUID clusterId) {
        return nodeService.getNodeCountByCluster(clusterId);
    }
    
    private Integer getRunningPodCount(UUID clusterId) {
        return podService.getPodCountByCluster(clusterId);
    }
}
package example.devops.services;

import example.devops.entity.MetricType;
import example.platform.AlertDto;
import example.platform.ClusterHealthDto;
import example.platform.RealtimeMetricDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class RealtimeDashboardService {

    @Autowired 
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private MetricService metricService;

    public void broadcastMetricUpdate(RealtimeMetricDto metric) {
        messagingTemplate.convertAndSend("/topic/metrics/" + metric.getCluster(), metric);
        messagingTemplate.convertAndSend("/topic/metrics/all", metric);
    }

     public void broadcastMetricUpdate(UUID clusterId, MetricType type, Double value, String unit) {
        RealtimeMetricDto metric = metricService.saveMetricAndConvertToDto(clusterId, type, value, unit);
        broadcastMetricUpdate(metric);
    }
    
    public void broadcastAlert(AlertDto alert) {
        messagingTemplate.convertAndSend("/topic/alerts/" + alert.getClusterId(), alert);
        messagingTemplate.convertAndSend("/topic/alerts/all", alert);
        
        if (alert.getSeverity().name().equals("CRITICAL") || alert.getSeverity().name().equals("FATAL")) {
            messagingTemplate.convertAndSend("/topic/alerts/critical", alert);
        }
    }
    
    public void broadcastAlertResolution(AlertDto alert) {
        messagingTemplate.convertAndSend("/topic/alerts/resolved/" + alert.getClusterId(), alert);
        messagingTemplate.convertAndSend("/topic/alerts/resolved/all", alert);
    }
    
    public void broadcastClusterHealth(ClusterHealthDto health) {
        messagingTemplate.convertAndSend("/topic/health/" + health.getClusterId(), health);
        messagingTemplate.convertAndSend("/topic/health/all", health);
    }
    
    public void broadcastHeatmapUpdate(UUID clusterId, Object heatmapData) {
        messagingTemplate.convertAndSend("/topic/heatmap/" + clusterId, heatmapData);
    }
    
    public void sendToUser(String username, String destination, Object data) {
        messagingTemplate.convertAndSendToUser(username, destination, data);
    }
}

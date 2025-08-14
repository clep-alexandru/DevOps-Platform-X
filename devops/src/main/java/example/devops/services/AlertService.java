package example.devops.services;

import example.devops.entity.Alert;
import example.devops.entity.AlertSeverity;
import example.devops.entity.MetricType;
import example.devops.repository.AlertRepository;
import example.devops.repository.ClusterRepository;
import example.devops.repository.NodeRepository;
import example.devops.repository.PodRepository;
import example.platform.AlertDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class AlertService {

    @Autowired
    private AlertRepository alertRepository;

    @Autowired
    private ClusterRepository clusterRepository;

    @Autowired
    private NodeRepository nodeRepository;

    @Autowired
    private PodRepository podRepository;

    @Autowired
    private RealtimeDashboardService realtimeDashboardService;

    public Alert createAlert(UUID clusterId, AlertSeverity severity, String message, MetricType metricType, Double thresholdValue, Double actualValue) {
        Alert alert = new Alert(clusterId, severity, message, metricType, thresholdValue, actualValue);
        Alert saved = alertRepository.save(alert);
        
        // Trimite alert prin WebSocket
        AlertDto alertDto = convertToDto(saved);
        realtimeDashboardService.broadcastAlert(alertDto);
        
        return saved;
    }
    
    public Alert createAlertNode(UUID clusterId, UUID nodeId, AlertSeverity severity, String message) {
        Alert alert = new Alert(clusterId, severity, message, null, null, null);
        alert.setNodeId(nodeId);
        Alert saved = alertRepository.save(alert);
        
        AlertDto alertDto = convertToDto(saved);
        realtimeDashboardService.broadcastAlert(alertDto);
        
        return saved;
    }
    
    public Alert createAlertPod(UUID clusterId, UUID podId, AlertSeverity severity, String message) {
        Alert alert = new Alert(clusterId, severity, message, null, null, null);
        alert.setPodId(podId);
        Alert saved = alertRepository.save(alert);
        
        AlertDto alertDto = convertToDto(saved);
        realtimeDashboardService.broadcastAlert(alertDto);
        
        return saved;
    }

    public void resolveAlert(UUID alertId) {
        alertRepository.findById(alertId).ifPresent(alert -> {
            alert.setResolved(true);
            alertRepository.save(alert);

            AlertDto alertDto = convertToDto(alert);
            realtimeDashboardService.broadcastAlertResolution(alertDto);
        });
    }

    public List<AlertDto> getActiveAlerts() {
        List<Alert> alerts = alertRepository.findByResolvedOrderByTriggeredAtDesc(false);
        return alerts.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public List<AlertDto> getActiveAlertsByCluster(UUID clusterId) {
        List<Alert> alerts = alertRepository.findByClusterIdAndResolvedOrderByTriggeredAtDesc(clusterId, false);
        return alerts.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public List<AlertDto> getRecentAlerts(int hours) {
        LocalDateTime since = LocalDateTime.now().minusHours(hours);
        List<Alert> alerts = alertRepository.findRecentAlerts(since);
        return alerts.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public Long getActiveAlertsCount(UUID clusterId) {
        return alertRepository.countActiveAlertsByCluster(clusterId);
    }
    
    public Long getCriticalAlertsCount(UUID clusterId) {
        return alertRepository.countActiveAlertsByClusterAndSeverity(clusterId, AlertSeverity.CRITICAL);
    }

    public AlertDto convertToDto(Alert alert){ 
        AlertDto dto = new AlertDto();
        dto.setId(alert.getId());
         dto.setNodeId(alert.getNodeId());
        dto.setPodId(alert.getPodId());
        dto.setSeverity(alert.getSeverity());
        dto.setMessage(alert.getMessage());
        dto.setDescription(alert.getDescription());
        dto.setMetricType(alert.getMetricType());
        dto.setThresholdValue(alert.getThresholdValue());
        dto.setActualValue(alert.getActualValue());
        dto.setResolved(alert.getResolved());
        
        clusterRepository.findById(alert.getClusterId())
                .ifPresent(cluster -> dto.setClusterName(cluster.getName()));
        
        if (alert.getNodeId() != null) {
            nodeRepository.findById(alert.getNodeId())
                    .ifPresent(node -> dto.setNodeName(node.getName()));
        }
        
        if (alert.getPodId() != null) {
            podRepository.findById(alert.getPodId())
                    .ifPresent(pod -> dto.setPodName(pod.getName()));
        }
        
        return dto;

    }
    
}

package example.devops.controller;

import example.devops.entity.MetricType;
import example.devops.services.ClusterHealthService;
import example.devops.services.MetricService;
import example.devops.services.AlertService;
import example.devops.services.RealtimeDashboardService;
import example.platform.ClusterHealthDto;
import example.platform.RealtimeMetricDto;
import example.platform.AlertDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/realtime")
@CrossOrigin(origins = "*")
public class RealtimeDashboardController {

    @Autowired
    private MetricService metricService;

    @Autowired
    private AlertService alertService;

    @Autowired
    private ClusterHealthService clusterHealthService;

    @Autowired
    private RealtimeDashboardService realtimeDashboardService;

    // ============= REST ENDPOINTS =============

    @GetMapping("/metrics/{clusterId}")
    public ResponseEntity<List<RealtimeMetricDto>> getRecentMetrics(
            @PathVariable UUID clusterId,
            @RequestParam(defaultValue = "30") int minutes) {
        List<RealtimeMetricDto> metrics = metricService.getRecentMetrics(clusterId, minutes);
        return ResponseEntity.ok(metrics);
    }

    @GetMapping("/metrics/{clusterId}/{type}")
    public ResponseEntity<List<RealtimeMetricDto>> getRecentMetricsByType(
            @PathVariable UUID clusterId,
            @PathVariable MetricType type,
            @RequestParam(defaultValue = "30") int minutes) {
        List<RealtimeMetricDto> metrics = metricService.getRecentMetricsByType(clusterId, type, minutes);
        return ResponseEntity.ok(metrics);
    }

    @GetMapping("/alerts/active")
    public ResponseEntity<List<AlertDto>> getActiveAlerts() {
        List<AlertDto> alerts = alertService.getActiveAlerts();
        return ResponseEntity.ok(alerts);
    }

    @GetMapping("/alerts/active/{clusterId}")
    public ResponseEntity<List<AlertDto>> getActiveAlertsByCluster(@PathVariable UUID clusterId) {
        List<AlertDto> alerts = alertService.getActiveAlertsByCluster(clusterId);
        return ResponseEntity.ok(alerts);
    }

    @GetMapping("/health/{clusterId}")
    public ResponseEntity<ClusterHealthDto> getClusterHealth(@PathVariable UUID clusterId) {
        ClusterHealthDto health = clusterHealthService.calculateClusterHealth(clusterId);
        return ResponseEntity.ok(health);
    }

    @GetMapping("/health/all")
    public ResponseEntity<List<ClusterHealthDto>> getAllClustersHealth() {
        List<ClusterHealthDto> healthList = clusterHealthService.getAllClustersHealth();
        return ResponseEntity.ok(healthList);
    }

    @PostMapping("/alerts/{alertId}/resolve")
    public ResponseEntity<Void> resolveAlert(@PathVariable UUID alertId) {
        alertService.resolveAlert(alertId);
        return ResponseEntity.ok().build();
    }

    // Manual trigger pentru testare
    @PostMapping("/test/metric/{clusterId}")
    public ResponseEntity<Void> sendTestMetric(
            @PathVariable UUID clusterId,
            @RequestParam MetricType type,
            @RequestParam Double value,
            @RequestParam(defaultValue = "%") String unit) {
        realtimeDashboardService.broadcastMetricUpdate(clusterId, type, value, unit);
        return ResponseEntity.ok().build();
    }


    @MessageMapping("/subscribe.cluster.{clusterId}")
    @SendTo("/topic/metrics/{clusterId}")
    public String subscribeToCluster(@DestinationVariable UUID clusterId) {
        return "Subscribed to cluster: " + clusterId;
    }

    @MessageMapping("/subscribe.alerts")
    @SendTo("/topic/alerts/all")
    public List<AlertDto> subscribeToAlerts() {
        return alertService.getActiveAlerts();
    }

    @MessageMapping("/subscribe.health")
    @SendTo("/topic/health/all")
    public List<ClusterHealthDto> subscribeToHealth() {
        return clusterHealthService.getAllClustersHealth();
    }

    @MessageMapping("/ping")
    @SendTo("/topic/pong")
    public Map<String, Object> handlePing() {
        return Map.of(
            "message", "pong",
            "timestamp", System.currentTimeMillis(),
            "server", "DevOps Platform X"
        );
    }
}

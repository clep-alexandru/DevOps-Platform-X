package example.devops.controller;

import example.devops.entity.AlertSeverity;
import example.devops.entity.MetricType;
import example.devops.services.AlertService;
import example.platform.AlertDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/alerts")
@CrossOrigin(origins = "*")
public class AlertsController {

    @Autowired
    private AlertService alertService;

    @GetMapping("/recent")
    public ResponseEntity<List<AlertDto>> getRecentAlerts(
            @RequestParam(defaultValue = "24") int hours) {
        List<AlertDto> alerts = alertService.getRecentAlerts(hours);
        return ResponseEntity.ok(alerts);
    }

    @GetMapping("/count/active/{clusterId}")
    public ResponseEntity<Long> getActiveAlertsCount(@PathVariable UUID clusterId) {
        Long count = alertService.getActiveAlertsCount(clusterId);
        return ResponseEntity.ok(count);
    }

    @GetMapping("/count/critical/{clusterId}")
    public ResponseEntity<Long> getCriticalAlertsCount(@PathVariable UUID clusterId) {
        Long count = alertService.getCriticalAlertsCount(clusterId);
        return ResponseEntity.ok(count);
    }

    @PostMapping("/create/{clusterId}")
    public ResponseEntity<AlertDto> createAlert(
            @PathVariable UUID clusterId,
            @RequestParam AlertSeverity severity,
            @RequestParam String message,
            @RequestParam(required = false) MetricType metricType,
            @RequestParam(required = false) Double thresholdValue,
            @RequestParam(required = false) Double actualValue,
            @RequestParam(required = false) UUID nodeId,
            @RequestParam(required = false) UUID podId) {
        
        AlertDto alert;
        if (nodeId != null) {
            alert = alertService.convertToDto(alertService.createAlertNode(clusterId, nodeId, severity, message));
        } else if (podId != null) {
            alert = alertService.convertToDto(alertService.createAlertPod(clusterId, podId, severity, message));
        } else {
            alert = alertService.convertToDto(alertService.createAlert(clusterId, severity, message, metricType, thresholdValue, actualValue));
        }
        
        return ResponseEntity.ok(alert);
    }

    @PutMapping("/{alertId}/resolve")
    public ResponseEntity<Void> resolveAlert(@PathVariable UUID alertId) {
        alertService.resolveAlert(alertId);
        return ResponseEntity.ok().build();
    }
}

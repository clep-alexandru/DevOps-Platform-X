package example.devops.controller;

import example.devops.entity.MetricType;
import example.devops.services.MetricService;
import example.devops.services.RealtimeDashboardService;
import example.platform.RealtimeMetricDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/metrics")
@CrossOrigin(origins = "*")
public class MetricsController {

    @Autowired
    private MetricService metricService;

    @Autowired
    private RealtimeDashboardService realtimeDashboardService;

    @GetMapping("/latest/{clusterId}/{type}")
    public ResponseEntity<RealtimeMetricDto> getLatestMetric(
            @PathVariable UUID clusterId,
            @PathVariable MetricType type) {
        RealtimeMetricDto metric = metricService.getLatestMetric(clusterId, type);
        return metric != null ? ResponseEntity.ok(metric) : ResponseEntity.notFound().build();
    }

    @GetMapping("/average/{clusterId}/{type}")
    public ResponseEntity<Double> getAverageMetric(
            @PathVariable UUID clusterId,
            @PathVariable MetricType type,
            @RequestParam(defaultValue = "60") int minutes) {
        Double avg = metricService.getAverageMetric(clusterId, type, minutes);
        return avg != null ? ResponseEntity.ok(avg) : ResponseEntity.notFound().build();
    }

    @GetMapping("/max/{clusterId}/{type}")
    public ResponseEntity<Double> getMaxMetric(
            @PathVariable UUID clusterId,
            @PathVariable MetricType type,
            @RequestParam(defaultValue = "60") int minutes) {
        Double max = metricService.getMaxMetric(clusterId, type, minutes);
        return max != null ? ResponseEntity.ok(max) : ResponseEntity.notFound().build();
    }

  @PostMapping("/push/{clusterId}")
public ResponseEntity<RealtimeMetricDto> pushMetric(
        @PathVariable UUID clusterId,
        @RequestParam MetricType type,
        @RequestParam Double value,
        @RequestParam(defaultValue = "%") String unit,
        @RequestParam(required = false) UUID nodeId,
        @RequestParam(required = false) UUID podId) {

    RealtimeMetricDto metric = metricService.saveMetricAndConvertToDto(clusterId, type, value, unit);
    if (nodeId != null) metric.setNodeId(nodeId);
    if (podId != null) metric.setPodId(podId);

    realtimeDashboardService.broadcastMetricUpdate(metric);
    return ResponseEntity.ok(metric);
}

}
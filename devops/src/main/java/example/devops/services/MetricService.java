package example.devops.services;

import example.devops.entity.Metric;
import example.devops.entity.Cluster;
import example.devops.entity.MetricType;
import example.devops.repository.MetricRepository;
import example.devops.repository.ClusterRepository;
import example.platform.ClusterDto;
import example.platform.RealtimeMetricDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class MetricService {

    @Autowired
    private MetricRepository metricRepository;

    @Autowired
    private ClusterRepository clusterRepository;

    public Metric saveMetric(Metric metric){
        return metricRepository.save(metric);
    }

   

    public RealtimeMetricDto saveMetricAndConvertToDto(UUID clusterId, MetricType type, Double value, String unit) {
        Cluster cluster = clusterRepository.findById(clusterId)
                .orElseThrow(() -> new IllegalArgumentException("Clusterul nu a fost gasit: " + clusterId));
        Metric metric = new Metric(cluster, type, value, unit);
        Metric saved = metricRepository.save(metric);
        return convertToRealtimeDto(saved);
    }
    

    public List<RealtimeMetricDto> getRecentMetrics(UUID clusterId, int minutes) {
        LocalDateTime since = LocalDateTime.now().minusMinutes(minutes);
        List<Metric> metrics = metricRepository.findRecentMetricByCluster(clusterId, since);
        return metrics.stream().map(this::convertToRealtimeDto)
                      .collect(Collectors.toList());
    }

    public List<RealtimeMetricDto> getRecentMetricsByType(UUID clusterId, MetricType type, int minutes) {
        LocalDateTime since = LocalDateTime.now().minusMinutes(minutes);
        List<Metric> metrics = metricRepository.findRecentMetricsByClusterAndType(clusterId, type, since);
        return metrics.stream().map(this::convertToRealtimeDto)
                       .collect(Collectors.toList());
    }

      public Double getAverageMetric(UUID clusterId, MetricType type, int minutes) {
        LocalDateTime since = LocalDateTime.now().minusMinutes(minutes);
        return metricRepository.getAverageMetricValue(clusterId, type, since);
    }
    
    public Double getMaxMetric(UUID clusterId, MetricType type, int minutes) {
        LocalDateTime since = LocalDateTime.now().minusMinutes(minutes);
        return metricRepository.getMaxMetricValue(clusterId, type, since);
    }
    
    public RealtimeMetricDto getLatestMetric(UUID clusterId, MetricType type) {
        Metric metric = metricRepository.findLatestMetricByClusterAndType(clusterId, type);
        return metric != null ? convertToRealtimeDto(metric) : null;
    }
    
    public void cleanupOldMetrics() {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(30);
        metricRepository.deleteOldMetrics(cutoff);
    }
    
  public RealtimeMetricDto convertToRealtimeDto(Metric metric) {
    RealtimeMetricDto dto = new RealtimeMetricDto();
    dto.setId(metric.getId());
    dto.setCluster(ClusterDto.fromEntity(metric.getCluster())); 
    dto.setNodeId(metric.getNodeId());
    dto.setPodId(metric.getPodId());
    dto.setType(metric.getType());
    dto.setValue(metric.getValue());
    dto.setUnit(metric.getUnit());
    dto.setLabels(metric.getLabels());
    dto.setTimestamp(metric.getTimestamp());
    return dto;
}

    
}

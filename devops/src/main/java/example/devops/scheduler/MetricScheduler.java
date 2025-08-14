package example.devops.scheduler;

import example.devops.entity.MetricType;
import example.devops.services.ClusterService;
import example.devops.services.MetricService;
import example.devops.services.RealtimeDashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Random;
import java.util.UUID;

@Component
@EnableScheduling
public class MetricScheduler {

    @Autowired private ClusterService clusterService;
    @Autowired private RealtimeDashboardService realtimeDashboardService;
    @Autowired private MetricService metricService;

    private final Random random = new Random();

    @Scheduled(fixedRate = 30000)
    public void generateSimulatedMetrics() {
        List<UUID> clusterIds = clusterService.getAllClusterIds();

        for (UUID clusterId : clusterIds) {
            double cpu  = 20 + random.nextDouble() * 60;
            double mem  = 30 + random.nextDouble() * 50;
            double disk = 10 + random.nextDouble() * 40;
            double netIn  = random.nextDouble() * 1000;
            double netOut = random.nextDouble() * 800;

            realtimeDashboardService.broadcastMetricUpdate(clusterId, MetricType.CPU_USAGE,    cpu,   "%");
            realtimeDashboardService.broadcastMetricUpdate(clusterId, MetricType.MEMORY_USAGE, mem,   "%");
            realtimeDashboardService.broadcastMetricUpdate(clusterId, MetricType.DISK_USAGE,   disk,  "%");
            realtimeDashboardService.broadcastMetricUpdate(clusterId, MetricType.NETWORK_IN,   netIn, "MB/s");
            realtimeDashboardService.broadcastMetricUpdate(clusterId, MetricType.NETWORK_OUT,  netOut,"MB/s");
        }
    }

    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanupOldMetrics() {
        metricService.cleanupOldMetrics();
    }
}

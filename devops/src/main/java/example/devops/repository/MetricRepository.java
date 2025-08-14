package example.devops.repository;

import example.devops.entity.Metric;
import example.devops.entity.MetricType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface MetricRepository extends JpaRepository<Metric, UUID> {

    @Query("""
        SELECT m FROM Metric m
        WHERE m.cluster.id = :clusterId
          AND m.timestamp >= :since
        ORDER BY m.timestamp DESC
    """)
    List<Metric> findRecentMetricByCluster(
            @Param("clusterId") UUID clusterId,
            @Param("since") LocalDateTime since);

    @Query("""
        SELECT m FROM Metric m
        WHERE m.cluster.id = :clusterId
          AND m.type = :type
          AND m.timestamp >= :since
        ORDER BY m.timestamp DESC
    """)
    List<Metric> findRecentMetricsByClusterAndType(
            @Param("clusterId") UUID clusterId,
            @Param("type") MetricType type,
            @Param("since") LocalDateTime since);

    @Query("""
        SELECT AVG(m.value) FROM Metric m
        WHERE m.cluster.id = :clusterId
          AND m.type = :type
          AND m.timestamp >= :since
    """)
    Double getAverageMetricValue(
            @Param("clusterId") UUID clusterId,
            @Param("type") MetricType type,
            @Param("since") LocalDateTime since);

    @Query("""
        SELECT MAX(m.value) FROM Metric m
        WHERE m.cluster.id = :clusterId
          AND m.type = :type
          AND m.timestamp >= :since
    """)
    Double getMaxMetricValue(
            @Param("clusterId") UUID clusterId,
            @Param("type") MetricType type,
            @Param("since") LocalDateTime since);

    @Query("""
        SELECT m FROM Metric m
        WHERE m.cluster.id = :clusterId
          AND m.type = :type
        ORDER BY m.timestamp DESC
    """)
    Metric findLatestMetricByClusterAndType(
            @Param("clusterId") UUID clusterId,
            @Param("type") MetricType type);

    @Query("""
        DELETE FROM Metric m
        WHERE m.timestamp < :cutoff
    """)
    void deleteOldMetrics(@Param("cutoff") LocalDateTime cutoff);
}

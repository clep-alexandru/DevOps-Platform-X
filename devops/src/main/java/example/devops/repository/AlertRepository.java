package example.devops.repository;

import example.devops.entity.Alert;
import example.devops.entity.AlertSeverity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;


@Repository
public interface AlertRepository extends JpaRepository<Alert, UUID> {

    List<Alert> findByClusterIdAndResolvedOrderByTriggeredAtDesc(UUID clusterId, Boolean resolved);

    List<Alert> findByResolvedOrderByTriggeredAtDesc(Boolean resolved);

    List<Alert> findByClusterIdAndSeverityAndResolvedOrderByTriggeredAtDesc(UUID clusterId, AlertSeverity severity, Boolean resolved);
    
    @Query("SELECT COUNT(a) FROM Alert a WHERE a.clusterId = :clusterId AND a.resolved = false")
    Long countActiveAlertsByCluster(@Param("clusterId") UUID clusterId);
    
    @Query("SELECT COUNT(a) FROM Alert a WHERE a.clusterId = :clusterId AND a.severity = :severity AND a.resolved = false")
    Long countActiveAlertsByClusterAndSeverity(@Param("clusterId") UUID clusterId, @Param("severity") AlertSeverity severity);
    
    @Query("SELECT a FROM Alert a WHERE a.triggeredAt >= :since ORDER BY a.triggeredAt DESC")
    List<Alert> findRecentAlerts(@Param("since") LocalDateTime since);
    
    @Query("SELECT a FROM Alert a WHERE a.clusterId = :clusterId AND a.triggeredAt >= :since ORDER BY a.triggeredAt DESC")
    List<Alert> findRecentAlertsByCluster(@Param("clusterId") UUID clusterId, @Param("since") LocalDateTime since);
}

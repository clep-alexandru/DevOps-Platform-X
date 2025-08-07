package example.devops.repository;

import example.devops.entity.Node;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface NodeRepository extends JpaRepository<Node, UUID> {
    List<Node> findByClusterId(UUID clusterId);
    List<Node> findByStatus(String status);
    Optional<Node> findByNameAndClusterId(String name, UUID clusterId);
    
    @Query("SELECT COUNT(n) FROM Node n WHERE n.cluster.id = :clusterId AND n.status = :status")
    Long countByClusterIdAndStatus(@Param("clusterId") UUID clusterId, @Param("status") String status);
}
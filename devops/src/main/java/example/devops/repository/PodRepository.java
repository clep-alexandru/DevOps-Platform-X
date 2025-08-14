package example.devops.repository;

import example.devops.entity.Pod;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


import java.util.List;
import java.util.UUID;


@Repository
public interface PodRepository extends JpaRepository<Pod,  UUID>{

    List<Pod> findByClusterId(UUID clusterId);
    List<Pod> findByNodeId(UUID nodeId);
    List<Pod> findByNamespace(String namespace);
    List<Pod> findByStatus(String status);
    void deleteByName(String name);
    
    @Query("SELECT p FROM Pod p WHERE p.cluster.id = :clusterId AND p.namespace = :namespace")
    List<Pod> findByClusterIdAndNamespace(@Param("clusterId") UUID clusterId, @Param("namespace") String namespace);

    @Query("SELECT COUNT(p) FROM Pod p WHERE p.cluster.id = :clusterId AND p.status = :status")
    Long countByClusterIdAndStatus(@Param("clusterId") UUID clusterId, @Param("status") String status);
}

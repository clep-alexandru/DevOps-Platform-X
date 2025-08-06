package  example.devops.repository;

import  example.devops.entity.Pipeline;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface PipelineRepository extends JpaRepository<Pipeline, UUID> {
    List<Pipeline> findByStatus(String status);
    List<Pipeline> findByCluster_Id(UUID clusterId);
}
package  example.devops.repository;

import  example.devops.entity.Pipeline;
import example.devops.entity.PipelineStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface PipelineRepository extends JpaRepository<Pipeline, UUID> {
    List<Pipeline> findByClusterIdAndStatus(UUID clusterId, PipelineStatus status);
}
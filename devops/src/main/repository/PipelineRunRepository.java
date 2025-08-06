package main.repository;

import entity.PipelineRun;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;


public interface PipelineRunRepository extends JpaRepository<PipelineRun, UUID> {
    List<PipelineRun> findByStatus(String status);
    List<PipelineRun> findByOrderIdOrderByCreatedAtDesc(UUID id);
    List<PipelineRun> findByOrderIdOrderByCreatedAtAsc(UUID id);
}

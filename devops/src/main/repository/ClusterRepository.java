package main.repository;

import entity.Cluster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ClusterRepository extends JpaRepository<Cluster, UUID> {
    @Query("SELECT c FROM Cluster C WHERE c.name = ?1")
    Optional<Cluster> findByName(String name);
    List<Cluster> findByStatus(String status);

}

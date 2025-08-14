package  example.devops.repository;

import  example.devops.entity.Cluster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ClusterRepository extends JpaRepository<Cluster, UUID> {
    @Query("SELECT c FROM Cluster c WHERE c.name = :name")
    Optional<Cluster> findByName(@Param("name") String name);

    List<Cluster> findByStatus(String status);

    @Query("select c.id from Cluster c")
    List<UUID> findAllIds();

}

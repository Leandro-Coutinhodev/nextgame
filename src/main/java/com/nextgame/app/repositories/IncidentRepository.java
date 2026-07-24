package com.nextgame.app.repositories;

import com.nextgame.app.entities.Incident;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface IncidentRepository extends JpaRepository<Incident, UUID> {

    List<Incident> findByArenaIdOrderByCreatedAtDesc(UUID arenaId);

    @Query("SELECT i FROM Incident i WHERE i.arenaId IN :arenaIds ORDER BY i.createdAt DESC")
    List<Incident> findByArenaIds(@Param("arenaIds") List<UUID> arenaIds);

    long countByArenaIdAndStatus(UUID arenaId, Incident.Status status);
}

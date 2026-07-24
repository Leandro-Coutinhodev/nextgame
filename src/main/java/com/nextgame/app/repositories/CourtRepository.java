package com.nextgame.app.repositories;

import com.nextgame.app.entities.Court;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CourtRepository extends JpaRepository<Court, UUID> {

    List<Court> findByArenaIdOrderByName(UUID arenaId);

    List<Court> findByArenaIdAndActiveTrueOrderByName(UUID arenaId);

    long countByArenaId(UUID arenaId);

    void deleteByArenaId(UUID arenaId);
}

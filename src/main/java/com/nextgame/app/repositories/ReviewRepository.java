package com.nextgame.app.repositories;

import com.nextgame.app.entities.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ReviewRepository extends JpaRepository<Review, UUID> {

    List<Review> findByArenaIdOrderByCreatedAtDesc(UUID arenaId);

    boolean existsByBookingId(UUID bookingId);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.arenaId = :arenaId")
    Double averageRating(@Param("arenaId") UUID arenaId);

    long countByArenaId(UUID arenaId);
}

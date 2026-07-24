package com.nextgame.app.repositories;

import com.nextgame.app.entities.Arena;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ArenaRepository extends JpaRepository<Arena, UUID> {

    List<Arena> findByOwnerIdOrderByCreatedAtDesc(UUID ownerId);

    List<Arena> findByStatusOrderByCreatedAtDesc(Arena.Status status);

    Page<Arena> findByStatusOrderByCreatedAtDesc(Arena.Status status, Pageable pageable);

    @Query("""
        SELECT a FROM Arena a
        WHERE a.status = 'APPROVED'
          AND (:q IS NULL OR LOWER(a.name) LIKE LOWER(CONCAT('%', :q, '%'))
                          OR LOWER(a.address) LIKE LOWER(CONCAT('%', :q, '%')))
        ORDER BY a.rating DESC, a.createdAt DESC
    """)
    List<Arena> searchApproved(@Param("q") String q);

    @Query("""
        SELECT a FROM Arena a
        WHERE a.status = 'APPROVED'
          AND (:q IS NULL OR LOWER(a.name) LIKE LOWER(CONCAT('%', :q, '%'))
                          OR LOWER(a.address) LIKE LOWER(CONCAT('%', :q, '%')))
    """)
    Page<Arena> searchApprovedPage(@Param("q") String q, Pageable pageable);

    long countByStatus(Arena.Status status);
}

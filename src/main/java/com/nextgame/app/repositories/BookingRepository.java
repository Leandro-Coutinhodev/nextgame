package com.nextgame.app.repositories;

import com.nextgame.app.entities.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BookingRepository extends JpaRepository<Booking, UUID> {

    List<Booking> findByClientIdOrderByDateDescStartTimeDesc(UUID clientId);

    List<Booking> findByArenaIdOrderByDateDescStartTimeDesc(UUID arenaId);

    org.springframework.data.domain.Page<Booking> findByArenaIdOrderByDateDescStartTimeDesc(
            UUID arenaId, org.springframework.data.domain.Pageable pageable);

    org.springframework.data.domain.Page<Booking> findByClientIdOrderByDateDescStartTimeDesc(
            UUID clientId, org.springframework.data.domain.Pageable pageable);

    List<Booking> findByArenaIdAndDateOrderByStartTime(UUID arenaId, LocalDate date);

    List<Booking> findByCourtIdAndDate(UUID courtId, LocalDate date);

    /**
     * Verifica se existe reserva ativa que sobreponha o intervalo [startTime, endTime)
     * na mesma quadra e data. Equivalente à checagem de conflito do backend original.
     */
    @Query("""
        SELECT b FROM Booking b
        WHERE b.courtId = :courtId
          AND b.date = :date
          AND b.status IN :activeStatuses
          AND b.startTime < :endTime
          AND b.endTime > :startTime
    """)
    Optional<Booking> findOverlapping(@Param("courtId") UUID courtId,
                                       @Param("date") LocalDate date,
                                       @Param("startTime") LocalTime startTime,
                                       @Param("endTime") LocalTime endTime,
                                       @Param("activeStatuses") List<Booking.Status> activeStatuses);

    long countByArenaId(UUID arenaId);

    @Query("SELECT b FROM Booking b WHERE b.arenaId IN :arenaIds AND b.date >= :since ORDER BY b.date DESC, b.startTime")
    List<Booking> findByArenaIdsSince(@Param("arenaIds") List<UUID> arenaIds, @Param("since") LocalDate since);
}

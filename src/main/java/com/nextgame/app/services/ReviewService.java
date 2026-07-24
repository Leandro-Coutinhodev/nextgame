package com.nextgame.app.services;

import com.nextgame.app.dtos.ReviewDto.*;
import com.nextgame.app.entities.Arena;
import com.nextgame.app.entities.Booking;
import com.nextgame.app.entities.Review;
import com.nextgame.app.entities.User;
import com.nextgame.app.exceptions.BadRequestException;
import com.nextgame.app.exceptions.ForbiddenException;
import com.nextgame.app.repositories.ArenaRepository;
import com.nextgame.app.repositories.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ArenaRepository arenaRepository;
    private final BookingService bookingService;

    private static final Set<Booking.Status> REVIEWABLE_STATUSES = Set.of(Booking.Status.COMPLETED, Booking.Status.PAID);

    @Transactional
    public ReviewResponse create(ReviewRequest req, User client) {
        Booking booking = bookingService.getOrThrow(req.getBookingId());

        if (!booking.getClientId().equals(client.getId())) {
            throw new ForbiddenException("Esta reserva não pertence a você");
        }
        if (!REVIEWABLE_STATUSES.contains(booking.getStatus())) {
            throw new BadRequestException("Só é possível avaliar reservas concluídas ou pagas");
        }
        if (reviewRepository.existsByBookingId(req.getBookingId())) {
            throw new BadRequestException("Esta reserva já foi avaliada");
        }

        Review review = Review.builder()
                .arenaId(booking.getArenaId())
                .clientId(client.getId())
                .clientName(client.getDisplayName())
                .bookingId(booking.getId())
                .rating(req.getRating())
                .comment(req.getComment())
                .build();

        review = reviewRepository.save(review);
        recalcArenaRating(booking.getArenaId());
        return ReviewResponse.from(review);
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> findByArena(UUID arenaId) {
        return reviewRepository.findByArenaIdOrderByCreatedAtDesc(arenaId).stream()
                .map(ReviewResponse::from)
                .collect(Collectors.toList());
    }

    /** Recalcula e persiste a média de avaliações da arena. */
    private void recalcArenaRating(UUID arenaId) {
        Double avg = reviewRepository.averageRating(arenaId);
        Arena arena = arenaRepository.findById(arenaId).orElse(null);
        if (arena != null) {
            arena.setRating(avg != null ? Math.round(avg * 10.0) / 10.0 : 0.0);
            arenaRepository.save(arena);
        }
    }
}

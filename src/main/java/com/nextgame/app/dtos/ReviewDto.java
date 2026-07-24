package com.nextgame.app.dtos;

import com.nextgame.app.entities.Review;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

public class ReviewDto {

    @Data
    public static class ReviewRequest {
        @NotNull(message = "Reserva é obrigatória")
        private UUID bookingId;

        @NotNull(message = "Nota é obrigatória")
        @Min(value = 1, message = "Nota mínima é 1")
        @Max(value = 5, message = "Nota máxima é 5")
        private Integer rating;

        private String comment;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReviewResponse {
        private UUID id;
        private UUID arenaId;
        private UUID clientId;
        private String clientName;
        private UUID bookingId;
        private Integer rating;
        private String comment;
        private Instant createdAt;

        public static ReviewResponse from(Review r) {
            return ReviewResponse.builder()
                    .id(r.getId())
                    .arenaId(r.getArenaId())
                    .clientId(r.getClientId())
                    .clientName(r.getClientName())
                    .bookingId(r.getBookingId())
                    .rating(r.getRating())
                    .comment(r.getComment())
                    .createdAt(r.getCreatedAt())
                    .build();
        }
    }
}

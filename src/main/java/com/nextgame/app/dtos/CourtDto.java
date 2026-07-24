package com.nextgame.app.dtos;

import com.nextgame.app.entities.Court;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class CourtDto {

    @Data
    public static class CourtRequest {
        @NotBlank(message = "Nome é obrigatório")
        private String name;

        @NotNull(message = "Modalidade é obrigatória")
        private Court.SportType sportType;

        @NotNull(message = "Tipo de piso é obrigatório")
        private Court.SurfaceType surfaceType;

        @NotNull(message = "Preço por hora é obrigatório")
        @DecimalMin(value = "0.0", inclusive = false, message = "Preço deve ser maior que zero")
        private BigDecimal pricePerHour;

        private Integer capacity;

        private List<String> imagePaths;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CourtResponse {
        private UUID id;
        private UUID arenaId;
        private String name;
        private Court.SportType sportType;
        private Court.SurfaceType surfaceType;
        private BigDecimal pricePerHour;
        private Integer capacity;
        private List<String> imagePaths;
        private boolean active;
        private Instant createdAt;

        public static CourtResponse from(Court c) {
            return CourtResponse.builder()
                    .id(c.getId())
                    .arenaId(c.getArenaId())
                    .name(c.getName())
                    .sportType(c.getSportType())
                    .surfaceType(c.getSurfaceType())
                    .pricePerHour(c.getPricePerHour())
                    .capacity(c.getCapacity())
                    .imagePaths(c.getImagePaths())
                    .active(c.isActive())
                    .createdAt(c.getCreatedAt())
                    .build();
        }
    }
}

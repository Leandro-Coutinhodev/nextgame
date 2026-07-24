package com.nextgame.app.dtos;

import com.nextgame.app.entities.Arena;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jdk.jshell.Snippet;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public class ArenaDto {

    @Data
    public static class ArenaRequest {
        @NotBlank(message = "Nome é obrigatório")
        @Size(max = 150)
        private String name;

        private String description;

        @NotBlank(message = "Endereço é obrigatório")
        private String address;

        private String city;
        private String phone;
        private List<String> paymentMethods;
        private LocalTime opensAt;
        private LocalTime closesAt;
        private List<String> imagePaths;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ArenaResponse {
        private UUID id;
        private UUID ownerId;
        private String name;
        private String description;
        private String address;
        private String city;
        private String phone;
        private Arena.Status status;
        private List<String> paymentMethods;
        private LocalTime opensAt;
        private LocalTime closesAt;
        private List<String> imagePaths;
        private Double rating;
        private Instant createdAt;

        // Campos agregados (preenchidos pelo service para telas públicas)
        private List<String> sports;
        private Double minPrice;
        private Integer courtCount;

        public static ArenaResponse from(Arena a) {
            return ArenaResponse.builder()
                    .id(a.getId())
                    .ownerId(a.getOwnerId())
                    .name(a.getName())
                    .description(a.getDescription())
                    .address(a.getAddress())
                    .city(a.getCity())
                    .phone(a.getPhone())
                    .status(a.getStatus())
                    .paymentMethods(a.getPaymentMethods())
                    .opensAt(a.getOpensAt())
                    .closesAt(a.getClosesAt())
                    .imagePaths(a.getImagePaths())
                    .rating(a.getRating())
                    .createdAt(a.getCreatedAt())
                    .build();
        }


    }
}

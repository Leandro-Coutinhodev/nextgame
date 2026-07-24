package com.nextgame.app.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "courts", indexes = {
        @Index(name = "idx_courts_arena", columnList = "arena_id")
})
@EntityListeners(AuditingEntityListener.class)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Court {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "arena_id", nullable = false)
    private UUID arenaId;

    @NotBlank
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String name;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "sport_type", nullable = false, length = 30)
    private SportType sportType;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "surface_type", nullable = false, length = 20)
    private SurfaceType surfaceType;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false)
    @Column(name = "price_per_hour", nullable = false, precision = 10, scale = 2)
    private BigDecimal pricePerHour;

    @Builder.Default
    @Column(nullable = false)
    private Integer capacity = 10;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "court_images", joinColumns = @JoinColumn(name = "court_id"))
    @Column(name = "path")
    @Builder.Default
    private List<String> imagePaths = new ArrayList<>();

    @Builder.Default
    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    public enum SportType {
        FUTSAL, FUTEBOL_CAMPO, FUTEBOL_SINTETICO, VOLEI, VOLEI_AREIA,
        FUTEVOLEI, HANDEBOL, BASQUETE, BEACH_TENNIS
    }

    public enum SurfaceType { AREIA, SALAO, SINTETICO, CAMPO }
}

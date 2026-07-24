package com.nextgame.app.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "arenas", indexes = {
        @Index(name = "idx_arenas_owner", columnList = "owner_id"),
        @Index(name = "idx_arenas_status", columnList = "status")
})
@EntityListeners(AuditingEntityListener.class)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Arena {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "owner_id", nullable = false)
    private UUID ownerId;

    @NotBlank
    @Size(max = 150)
    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 2000)
    private String description;

    @NotBlank
    @Column(nullable = false, length = 255)
    private String address;

    @Builder.Default
    @Column(length = 100)
    private String city = "Cametá";

    @Column(length = 20)
    private String phone;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(nullable = false, length = 20)
    private Status status = Status.PENDING;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "arena_payment_methods", joinColumns = @JoinColumn(name = "arena_id"))
    @Column(name = "method")
    @Builder.Default
    private List<String> paymentMethods = new ArrayList<>(List.of("pix"));

    @Builder.Default
    @Column(nullable = false)
    private LocalTime opensAt = LocalTime.of(6, 0);

    @Builder.Default
    @Column(nullable = false)
    private LocalTime closesAt = LocalTime.of(23, 0);

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "arena_images", joinColumns = @JoinColumn(name = "arena_id"))
    @Column(name = "path")
    @Builder.Default
    private List<String> imagePaths = new ArrayList<>();

    @Builder.Default
    @Column(nullable = false)
    private Double rating = 0.0;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    public enum Status { PENDING, APPROVED, REJECTED }


}

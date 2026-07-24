package com.nextgame.app.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "bookings", indexes = {
        @Index(name = "idx_bookings_arena_date", columnList = "arena_id,date"),
        @Index(name = "idx_bookings_court_date_start", columnList = "court_id,date,start_time")
})
@EntityListeners(AuditingEntityListener.class)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "arena_id", nullable = false)
    private UUID arenaId;

    @Column(name = "court_id", nullable = false)
    private UUID courtId;

    @Column(name = "client_id", nullable = false)
    private UUID clientId;

    @NotNull
    @Column(nullable = false)
    private LocalDate date;

    @NotNull
    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @NotNull
    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    @NotNull
    @Column(name = "total_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPrice;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(nullable = false, length = 20)
    private Status status = Status.PENDING;

    @Builder.Default
    @Column(name = "payment_method", length = 20)
    private String paymentMethod = "pix";

    @NotNull
    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(name = "payment_status", nullable = false, length = 20)
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    @Column(name = "payment_id", length = 60)
    private String paymentId;

    /** Valor definido pelo cliente para ser pago via Pix. Nulo até o split ser definido. */
    @Column(name = "pix_amount", precision = 10, scale = 2)
    private BigDecimal pixAmount;

    /** Valor definido pelo cliente para ser pago em espécie na arena. Nulo até o split ser definido. */
    @Column(name = "cash_amount", precision = 10, scale = 2)
    private BigDecimal cashAmount;

    /** Momento em que a parte do Pix foi confirmada como paga. */
    @Column(name = "pix_paid_at")
    private Instant pixPaidAt;

    /** Momento em que um funcionário confirmou o recebimento da parte em espécie. */
    @Column(name = "cash_confirmed_at")
    private Instant cashConfirmedAt;

    /** Funcionário/dono que confirmou o recebimento em espécie. */
    @Column(name = "cash_confirmed_by")
    private UUID cashConfirmedBy;

    @Column(length = 500)
    private String notes;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private Instant updatedAt;

    public enum Status { PENDING, CONFIRMED, PAID, CANCELLED, COMPLETED, NO_SHOW }

    /** PARTIALLY_PAID = uma das duas partes (Pix ou espécie) já foi confirmada, mas não as duas. */
    public enum PaymentStatus { PENDING, PARTIALLY_PAID, PAID, FAILED }

    /** true quando o cliente optou por dividir o pagamento entre Pix e espécie. */
    public boolean isSplitPayment() {
        return cashAmount != null && cashAmount.compareTo(BigDecimal.ZERO) > 0
                && pixAmount != null && pixAmount.compareTo(BigDecimal.ZERO) > 0;
    }

    /** Status considerados "ativos" para efeito de checagem de conflito de horário. */
    public static final Status[] ACTIVE_STATUSES = { Status.PENDING, Status.CONFIRMED, Status.PAID, Status.COMPLETED };
}

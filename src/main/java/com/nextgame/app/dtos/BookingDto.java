package com.nextgame.app.dtos;

import com.nextgame.app.entities.Booking;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public class BookingDto {

    @Data
    public static class BookingRequest {
        @NotNull(message = "Quadra é obrigatória")
        private UUID courtId;

        @NotNull(message = "Data é obrigatória")
        private LocalDate date;

        @NotNull(message = "Horário de início é obrigatório")
        private LocalTime startTime;

        @NotNull(message = "Horário de término é obrigatório")
        private LocalTime endTime;

        private String notes;
    }

    /** Cliente informa quanto quer pagar via Pix e quanto em espécie. A soma deve bater com o total da reserva. */
    @Data
    public static class PaymentSplitRequest {
        @NotNull(message = "Valor no Pix é obrigatório (pode ser 0)")
        private BigDecimal pixAmount;

        @NotNull(message = "Valor em espécie é obrigatório (pode ser 0)")
        private BigDecimal cashAmount;
    }

    @Data
    public static class StatusUpdateRequest {
        @NotNull(message = "Status é obrigatório")
        private Booking.Status status;
    }

    @Data
    public static class RescheduleRequest {
        @NotNull(message = "Data é obrigatória")
        private LocalDate date;

        @NotNull(message = "Horário de início é obrigatório")
        private LocalTime startTime;

        @NotNull(message = "Horário de término é obrigatório")
        private LocalTime endTime;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BookingResponse {
        private UUID id;
        private UUID arenaId;
        private String arenaName;
        private UUID courtId;
        private String courtName;
        private UUID clientId;
        private String clientName;
        private LocalDate date;
        private LocalTime startTime;
        private LocalTime endTime;
        private BigDecimal totalPrice;
        private Booking.Status status;
        private String paymentMethod;
        private Booking.PaymentStatus paymentStatus;
        private String paymentId;
        private String notes;
        private Instant createdAt;
        private Instant updatedAt;

        // Divisão Pix + espécie
        private BigDecimal pixAmount;
        private BigDecimal cashAmount;
        private boolean pixPaid;
        private boolean cashConfirmed;
        private Instant pixPaidAt;
        private Instant cashConfirmedAt;
        /** Quanto ainda falta pagar (Pix pendente + espécie pendente). */
        private BigDecimal pendingAmount;
        /** Quanto já foi efetivamente pago (Pix confirmado + espécie confirmada). */
        private BigDecimal paidAmount;

        public static BookingResponse from(Booking b) {
            BigDecimal pix = b.getPixAmount() != null ? b.getPixAmount() : BigDecimal.ZERO;
            BigDecimal cash = b.getCashAmount() != null ? b.getCashAmount() : BigDecimal.ZERO;
            boolean pixPaid = b.getPixPaidAt() != null;
            boolean cashConfirmed = b.getCashConfirmedAt() != null;

            BigDecimal paid = BigDecimal.ZERO;
            if (pixPaid) paid = paid.add(pix);
            if (cashConfirmed) paid = paid.add(cash);
            BigDecimal pending = b.getTotalPrice() != null ? b.getTotalPrice().subtract(paid) : BigDecimal.ZERO;

            return BookingResponse.builder()
                    .id(b.getId())
                    .arenaId(b.getArenaId())
                    .courtId(b.getCourtId())
                    .clientId(b.getClientId())
                    .date(b.getDate())
                    .startTime(b.getStartTime())
                    .endTime(b.getEndTime())
                    .totalPrice(b.getTotalPrice())
                    .status(b.getStatus())
                    .paymentMethod(b.getPaymentMethod())
                    .paymentStatus(b.getPaymentStatus())
                    .paymentId(b.getPaymentId())
                    .notes(b.getNotes())
                    .createdAt(b.getCreatedAt())
                    .updatedAt(b.getUpdatedAt())
                    .pixAmount(pix)
                    .cashAmount(cash)
                    .pixPaid(pixPaid)
                    .cashConfirmed(cashConfirmed)
                    .pixPaidAt(b.getPixPaidAt())
                    .cashConfirmedAt(b.getCashConfirmedAt())
                    .paidAmount(paid)
                    .pendingAmount(pending)
                    .build();
        }
    }

    @Data
    @Builder
    public static class PixResponse {
        private String paymentId;
        private String pixKey;
        private String qrCodePayload;
        /** Valor cobrado no Pix (pode ser menor que o total, se houver parte em espécie). */
        private BigDecimal amount;
        private BigDecimal totalPrice;
        private BigDecimal cashAmount;
        private boolean hasCashPending;
    }

    @Data
    @Builder
    public static class AvailabilitySlot {
        private String time;       // "HH:mm"
        private boolean available;
    }
}

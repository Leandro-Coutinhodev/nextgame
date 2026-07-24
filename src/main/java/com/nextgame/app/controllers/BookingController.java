package com.nextgame.app.controllers;

import com.nextgame.app.dtos.BookingDto.*;
import com.nextgame.app.entities.User;
import com.nextgame.app.security.JwtAuthFilter;
import com.nextgame.app.services.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Equivalente ao booking_routes.py.
 */
@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    public ResponseEntity<BookingResponse> create(@Valid @RequestBody BookingRequest req) {
        return ResponseEntity.ok(bookingService.create(req, currentUser()));
    }

    @GetMapping("/me")
    public ResponseEntity<?> mine(@RequestParam(required = false) Integer page,
                                    @RequestParam(required = false) Integer size) {
        if (page != null) {
            var pageable = org.springframework.data.domain.PageRequest.of(page, size != null ? size : 10);
            return ResponseEntity.ok(bookingService.findByClientPaged(currentUser().getId(), pageable));
        }
        return ResponseEntity.ok(bookingService.findByClient(currentUser().getId()));
    }

    @GetMapping("/by-arena/{arenaId}")
    public ResponseEntity<?> byArena(
            @PathVariable UUID arenaId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        if (page != null && date == null) {
            var pageable = org.springframework.data.domain.PageRequest.of(page, size != null ? size : 10);
            return ResponseEntity.ok(bookingService.findByArenaPaged(arenaId, pageable));
        }
        return ResponseEntity.ok(bookingService.findByArena(arenaId, date));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<BookingResponse> updateStatus(@PathVariable UUID id,
                                                          @Valid @RequestBody StatusUpdateRequest req) {
        return ResponseEntity.ok(bookingService.updateStatus(id, req.getStatus(), currentUser()));
    }

    @PutMapping("/{id}/reschedule")
    public ResponseEntity<BookingResponse> reschedule(@PathVariable UUID id,
                                                        @Valid @RequestBody RescheduleRequest req) {
        return ResponseEntity.ok(bookingService.reschedule(id, req, currentUser()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookingResponse> byId(@PathVariable UUID id) {
        return ResponseEntity.ok(bookingService.findByIdForClient(id, currentUser()));
    }

    @PutMapping("/{id}/payment-split")
    public ResponseEntity<BookingResponse> definePaymentSplit(@PathVariable UUID id,
                                                                @Valid @RequestBody PaymentSplitRequest req) {
        return ResponseEntity.ok(bookingService.definePaymentSplit(id, req, currentUser()));
    }

    @PostMapping("/{id}/pay-pix")
    public ResponseEntity<PixResponse> payPix(@PathVariable UUID id) {
        return ResponseEntity.ok(bookingService.generatePix(id, currentUser()));
    }

    @PostMapping("/{id}/confirm-pix")
    public ResponseEntity<BookingResponse> confirmPix(@PathVariable UUID id) {
        return ResponseEntity.ok(bookingService.confirmPix(id, currentUser()));
    }

    /** Usado pelo funcionário/dono na arena para confirmar o recebimento da parte em espécie. */
    @PostMapping("/{id}/confirm-cash")
    public ResponseEntity<BookingResponse> confirmCash(@PathVariable UUID id) {
        return ResponseEntity.ok(bookingService.confirmCashPayment(id, currentUser()));
    }

    private User currentUser() {
        return JwtAuthFilter.getCurrentUser();
    }
}

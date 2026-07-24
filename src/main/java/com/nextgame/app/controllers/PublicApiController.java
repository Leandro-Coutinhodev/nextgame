package com.nextgame.app.controllers;

import com.nextgame.app.dtos.ArenaDto.ArenaResponse;
import com.nextgame.app.dtos.BookingDto.AvailabilitySlot;
import com.nextgame.app.entities.Court;
import com.nextgame.app.services.ArenaService;
import com.nextgame.app.services.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Equivalente ao public_routes.py — endpoints sem autenticação usados
 * pela landing page e pela tela de detalhe da arena.
 */
@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class PublicApiController {

    private final ArenaService arenaService;
    private final BookingService bookingService;

    @GetMapping("/arenas")
    public ResponseEntity<?> arenas(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String sport,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {

        if (page != null) {
            var pageable = org.springframework.data.domain.PageRequest.of(
                    page, size != null ? size : 12,
                    org.springframework.data.domain.Sort.by("rating").descending());
            return ResponseEntity.ok(arenaService.searchPublicPaged(q, pageable));
        }
        return ResponseEntity.ok(arenaService.searchPublic(q, sport));
    }

    @GetMapping("/arenas/{id}")
    public ResponseEntity<ArenaResponse> arenaDetail(@PathVariable UUID id) {
        return ResponseEntity.ok(arenaService.getPublicDetail(id));
    }

    @GetMapping("/courts/{id}/availability")
    public ResponseEntity<List<AvailabilitySlot>> availability(
            @PathVariable UUID id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(bookingService.getAvailability(id, date));
    }

    @GetMapping("/sports")
    public ResponseEntity<List<String>> sports() {
        return ResponseEntity.ok(
                Arrays.stream(Court.SportType.values()).map(Enum::name).collect(Collectors.toList())
        );
    }
}

package com.nextgame.app.controllers;

import com.nextgame.app.dtos.CourtDto.*;
import com.nextgame.app.entities.User;
import com.nextgame.app.security.JwtAuthFilter;
import com.nextgame.app.services.CourtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Equivalente ao court_routes.py.
 * POST   /api/courts/{arenaId}
 * GET    /api/courts/by-arena/{arenaId}
 * PUT    /api/courts/{id}
 * DELETE /api/courts/{id}
 */
@RestController
@RequestMapping("/api/courts")
@RequiredArgsConstructor
public class CourtController {

    private final CourtService courtService;

    @PostMapping("/{arenaId}")
    public ResponseEntity<CourtResponse> create(@PathVariable UUID arenaId, @Valid @RequestBody CourtRequest req) {
        return ResponseEntity.ok(courtService.create(arenaId, req, currentUser()));
    }

    @GetMapping("/by-arena/{arenaId}")
    public ResponseEntity<List<CourtResponse>> byArena(@PathVariable UUID arenaId) {
        return ResponseEntity.ok(courtService.findByArena(arenaId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CourtResponse> update(@PathVariable UUID id, @Valid @RequestBody CourtRequest req) {
        return ResponseEntity.ok(courtService.update(id, req, currentUser()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        courtService.delete(id, currentUser());
        return ResponseEntity.noContent().build();
    }

    private User currentUser() {
        return JwtAuthFilter.getCurrentUser();
    }
}

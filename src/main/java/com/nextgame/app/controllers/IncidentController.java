package com.nextgame.app.controllers;

import com.nextgame.app.dtos.IncidentDto.*;
import com.nextgame.app.entities.User;
import com.nextgame.app.security.JwtAuthFilter;
import com.nextgame.app.services.IncidentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/** Equivalente ao incident_routes.py. */
@RestController
@RequestMapping("/api/incidents")
@RequiredArgsConstructor
public class IncidentController {

    private final IncidentService incidentService;

    @PostMapping
    public ResponseEntity<IncidentResponse> create(@Valid @RequestBody IncidentRequest req) {
        return ResponseEntity.ok(incidentService.create(req, currentUser()));
    }

    @GetMapping("/by-arena/{arenaId}")
    public ResponseEntity<List<IncidentResponse>> byArena(@PathVariable UUID arenaId) {
        return ResponseEntity.ok(incidentService.findByArena(arenaId));
    }

    @GetMapping("/owner-inbox")
    public ResponseEntity<List<IncidentResponse>> ownerInbox() {
        return ResponseEntity.ok(incidentService.findOwnerInbox(currentUser().getId()));
    }

    @PutMapping("/{id}/resolve")
    public ResponseEntity<IncidentResponse> resolve(@PathVariable UUID id, @RequestBody ResolveRequest req) {
        return ResponseEntity.ok(incidentService.resolve(id, req.getResolutionNotes(), currentUser()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        incidentService.delete(id, currentUser());
        return ResponseEntity.noContent().build();
    }

    private User currentUser() {
        return JwtAuthFilter.getCurrentUser();
    }
}

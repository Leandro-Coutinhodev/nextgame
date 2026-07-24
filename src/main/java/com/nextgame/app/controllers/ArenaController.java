package com.nextgame.app.controllers;

import com.nextgame.app.dtos.ArenaDto.*;
import com.nextgame.app.entities.User;
import com.nextgame.app.security.JwtAuthFilter;
import com.nextgame.app.services.ArenaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Equivalente ao arena_routes.py.
 * POST   /api/arenas
 * GET    /api/arenas/mine
 * PUT    /api/arenas/{id}
 * DELETE /api/arenas/{id}
 */
@RestController
@RequestMapping("/api/arenas")
@RequiredArgsConstructor
public class ArenaController {

    private final ArenaService arenaService;

    @PostMapping
    public ResponseEntity<ArenaResponse> create(@Valid @RequestBody ArenaRequest req) {
        return ResponseEntity.ok(arenaService.create(req, currentUser()));
    }

    @GetMapping("/mine")
    public ResponseEntity<List<ArenaResponse>> mine() {
        return ResponseEntity.ok(arenaService.findMine(currentUser().getId()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ArenaResponse> update(@PathVariable UUID id, @Valid @RequestBody ArenaRequest req) {
        return ResponseEntity.ok(arenaService.update(id, req, currentUser()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        arenaService.delete(id, currentUser());
        return ResponseEntity.noContent().build();
    }

    private User currentUser() {
        return JwtAuthFilter.getCurrentUser();
    }
}

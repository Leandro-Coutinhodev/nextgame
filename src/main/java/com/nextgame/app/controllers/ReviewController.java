package com.nextgame.app.controllers;

import com.nextgame.app.dtos.ReviewDto.*;
import com.nextgame.app.entities.User;
import com.nextgame.app.security.JwtAuthFilter;
import com.nextgame.app.services.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping("/api/reviews")
    public ResponseEntity<ReviewResponse> create(@Valid @RequestBody ReviewRequest req) {
        User client = JwtAuthFilter.getCurrentUser();
        return ResponseEntity.ok(reviewService.create(req, client));
    }

    /** Público — exibido na tela de detalhe da arena. */
    @GetMapping("/api/public/arenas/{arenaId}/reviews")
    public ResponseEntity<List<ReviewResponse>> byArena(@PathVariable UUID arenaId) {
        return ResponseEntity.ok(reviewService.findByArena(arenaId));
    }
}

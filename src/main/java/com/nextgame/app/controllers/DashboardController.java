package com.nextgame.app.controllers;

import com.nextgame.app.dtos.DashboardDto.OwnerSummary;
import com.nextgame.app.security.JwtAuthFilter;
import com.nextgame.app.services.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** Equivalente ao dashboard_routes.py. */
@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/owner-summary")
    public ResponseEntity<OwnerSummary> ownerSummary(@RequestParam(defaultValue = "30") int days) {
        var user = JwtAuthFilter.getCurrentUser();
        return ResponseEntity.ok(dashboardService.ownerSummary(user.getId(), days));
    }
}

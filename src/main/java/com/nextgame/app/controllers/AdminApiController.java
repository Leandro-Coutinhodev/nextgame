package com.nextgame.app.controllers;

import com.nextgame.app.dtos.ArenaDto.ArenaResponse;
import com.nextgame.app.dtos.DashboardDto.AdminStats;
import com.nextgame.app.dtos.UserResponse;
import com.nextgame.app.entities.Arena;
import com.nextgame.app.entities.User;
import com.nextgame.app.services.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Equivalente ao admin_routes.py. */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminApiController {

    private final AdminService adminService;

    @GetMapping("/arenas")
    public ResponseEntity<?> arenas(@RequestParam(required = false) Arena.Status status,
                                     @RequestParam(required = false) Integer page,
                                     @RequestParam(required = false) Integer size) {
        if (page != null) {
            var pageable = org.springframework.data.domain.PageRequest.of(page, size != null ? size : 10);
            return ResponseEntity.ok(adminService.findArenasByStatusPaged(status, pageable));
        }
        return ResponseEntity.ok(adminService.findArenasByStatus(status));
    }

    @PutMapping("/arenas/{id}/status")
    public ResponseEntity<ArenaResponse> updateArenaStatus(@PathVariable UUID id, @RequestBody Map<String, String> body) {
        Arena.Status status = Arena.Status.valueOf(body.get("status").toUpperCase());
        return ResponseEntity.ok(adminService.updateArenaStatus(id, status));
    }

    @GetMapping("/users")
    public ResponseEntity<?> users(@RequestParam(required = false) User.Role role,
                                    @RequestParam(required = false) Integer page,
                                    @RequestParam(required = false) Integer size) {
        if (page != null) {
            var pageable = org.springframework.data.domain.PageRequest.of(page, size != null ? size : 10);
            return ResponseEntity.ok(adminService.findUsersPaged(role, pageable));
        }
        return ResponseEntity.ok(adminService.findUsers(role));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable UUID id) {
        adminService.deleteUser(id, com.nextgame.app.security.JwtAuthFilter.getCurrentUser());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/stats")
    public ResponseEntity<AdminStats> stats() {
        return ResponseEntity.ok(adminService.stats());
    }
}

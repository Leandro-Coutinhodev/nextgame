package com.nextgame.app.controllers;

import com.nextgame.app.dtos.EmployeeDto.*;
import com.nextgame.app.dtos.UserResponse;
import com.nextgame.app.entities.User;
import com.nextgame.app.security.JwtAuthFilter;
import com.nextgame.app.services.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/** Equivalente ao employee_routes.py. */
@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @PostMapping
    public ResponseEntity<UserResponse> create(@Valid @RequestBody EmployeeRequest req) {
        return ResponseEntity.ok(employeeService.create(req, currentUser()));
    }

    @GetMapping("/by-arena/{arenaId}")
    public ResponseEntity<List<UserResponse>> byArena(@PathVariable UUID arenaId) {
        return ResponseEntity.ok(employeeService.findByArena(arenaId));
    }

    @PutMapping("/{id}/assign")
    public ResponseEntity<UserResponse> assign(@PathVariable UUID id, @Valid @RequestBody AssignRequest req) {
        return ResponseEntity.ok(employeeService.assign(id, req.getArenaId(), currentUser()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(@PathVariable UUID id) {
        employeeService.deactivate(id, currentUser());
        return ResponseEntity.noContent().build();
    }

    private User currentUser() {
        return JwtAuthFilter.getCurrentUser();
    }
}

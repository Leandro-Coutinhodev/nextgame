package com.nextgame.app.controllers;

import com.nextgame.app.dtos.*;
import com.nextgame.app.entities.User;
import com.nextgame.app.security.JwtAuthFilter;
import com.nextgame.app.services.UserService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * API de autenticação usada pelas telas de login e cadastro.
 *
 * POST /api/auth/register/client
 * POST /api/auth/register/arena-owner
 * POST /api/auth/login
 * POST /api/auth/logout
 * GET  /api/auth/me
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthRestController {

    private final UserService userService;

    @PostMapping("/register/client")
    public ResponseEntity<AuthResponse> registerClient(@Valid @RequestBody RegisterClientRequest req,
                                                         HttpServletResponse response) {
        return ResponseEntity.ok(userService.registerClient(req, response));
    }

    @PostMapping("/register/arena-owner")
    public ResponseEntity<AuthResponse> registerArenaOwner(@Valid @RequestBody RegisterArenaOwnerRequest req,
                                                             HttpServletResponse response) {
        return ResponseEntity.ok(userService.registerArenaOwner(req, response));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest req,
                                               HttpServletResponse response) {
        return ResponseEntity.ok(userService.login(req, response));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletResponse response) {
        userService.logout(response);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(
            @CookieValue(value = "refresh_token", required = false) String refreshTokenCookie,
            @RequestHeader(value = "X-Refresh-Token", required = false) String refreshTokenHeader,
            HttpServletResponse response) {
        String refreshToken = refreshTokenCookie != null ? refreshTokenCookie : refreshTokenHeader;
        return ResponseEntity.ok(userService.refreshAccessToken(refreshToken, response));
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> me() {
        User user = JwtAuthFilter.getCurrentUser();
        if (user == null) {
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.ok(UserResponse.from(user));
    }
}

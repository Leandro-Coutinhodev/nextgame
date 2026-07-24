package com.nextgame.app.services;

import com.nextgame.app.dtos.*;
import com.nextgame.app.entities.User;
import com.nextgame.app.exceptions.BadRequestException;
import com.nextgame.app.repositories.UserRepository;
import com.nextgame.app.security.JwtUtil;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Transactional
    public AuthResponse registerClient(RegisterClientRequest req, HttpServletResponse response) {
        validateEmailUnique(req.getEmail());

        User user = User.builder()
                .name(req.getName())
                .socialName(req.getSocialName())
                .email(req.getEmail().toLowerCase())
                .passwordHash(passwordEncoder.encode(req.getPassword()))
                .phone(req.getPhone())
                .role(User.Role.CLIENT)
                .active(true)
                .build();

        user = userRepository.save(user);
        log.info("Cliente registrado: {} ({})", user.getEmail(), user.getId());
        return buildAuthResponse(user, response);
    }

    @Transactional
    public AuthResponse registerArenaOwner(RegisterArenaOwnerRequest req, HttpServletResponse response) {
        validateEmailUnique(req.getEmail());
        validateCpfUnique(req.getCpf());

        User user = User.builder()
                .name(req.getName())
                .email(req.getEmail().toLowerCase())
                .passwordHash(passwordEncoder.encode(req.getPassword()))
                .cpf(req.getCpf())
                .phone(req.getPhone())
                .role(User.Role.ARENA_OWNER)
                .active(true)
                .build();

        user = userRepository.save(user);
        log.info("Proprietário registrado: {} ({})", user.getEmail(), user.getId());
        return buildAuthResponse(user, response);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req, HttpServletResponse response) {
        User user = userRepository.findByEmailIgnoreCase(req.getEmail())
                .orElseThrow(() -> new BadCredentialsException("E-mail ou senha inválidos"));

        if (!user.isActive()) {
            throw new BadRequestException("Usuário inativo");
        }
        if (!passwordEncoder.matches(req.getPassword(), user.getPasswordHash())) {
            throw new BadCredentialsException("E-mail ou senha inválidos");
        }

        log.info("Login: {} (role={})", user.getEmail(), user.getRole());
        return buildAuthResponse(user, response);
    }

    public void logout(HttpServletResponse response) {
        clearCookie(response, "access_token");
        clearCookie(response, "refresh_token");
    }

    /**
     * Gera um novo access token a partir de um refresh token válido.
     * Equivalente ao fluxo de renovação silenciosa de sessão.
     */
    @Transactional(readOnly = true)
    public AuthResponse refreshAccessToken(String refreshToken, HttpServletResponse response) {
        if (refreshToken == null || !jwtUtil.isValid(refreshToken) || !jwtUtil.isRefreshToken(refreshToken)) {
            throw new BadRequestException("Refresh token inválido ou expirado");
        }

        UUID userId = jwtUtil.extractUserId(refreshToken);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BadRequestException("Usuário não encontrado"));

        if (!user.isActive()) {
            throw new BadRequestException("Usuário inativo");
        }

        String newAccessToken = jwtUtil.generateAccessToken(user);
        setAuthCookie(response, "access_token", newAccessToken, (int) (jwtUtil.getAccessExpirationMs() / 1000));

        return AuthResponse.builder()
                .user(UserResponse.from(user))
                .accessToken(newAccessToken)
                .build();
    }

    // ── Helpers ──────────────────────────────────────────────

    private void validateEmailUnique(String email) {
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new BadRequestException("E-mail já cadastrado");
        }
    }

    private void validateCpfUnique(String cpf) {
        if (cpf != null && !cpf.isBlank() && userRepository.existsByCpf(cpf)) {
            throw new BadRequestException("CPF já cadastrado");
        }
    }

    private AuthResponse buildAuthResponse(User user, HttpServletResponse response) {
        String accessToken = jwtUtil.generateAccessToken(user);
        String refreshToken = jwtUtil.generateRefreshToken(user.getId());

        setAuthCookie(response, "access_token", accessToken, (int) (jwtUtil.getAccessExpirationMs() / 1000));
        setAuthCookie(response, "refresh_token", refreshToken, (int) (jwtUtil.getRefreshExpirationMs() / 1000));

        return AuthResponse.builder()
                .user(UserResponse.from(user))
                .accessToken(accessToken)
                .build();
    }

    private void setAuthCookie(HttpServletResponse response, String name, String value, int maxAge) {
        Cookie cookie = new Cookie(name, value);
        cookie.setHttpOnly(true);
        cookie.setSecure(false); // true em produção com HTTPS
        cookie.setPath("/");
        cookie.setMaxAge(maxAge);
        response.addCookie(cookie);
    }

    private void clearCookie(HttpServletResponse response, String name) {
        Cookie cookie = new Cookie(name, "");
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
    }
}

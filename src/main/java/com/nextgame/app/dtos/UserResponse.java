package com.nextgame.app.dtos;

import com.nextgame.app.entities.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/** Nunca inclui passwordHash — é o formato seguro para devolver ao front-end. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {

    private UUID id;
    private String name;
    private String socialName;
    private String email;
    private User.Role role;
    private String cpf;
    private String phone;
    private UUID employerArenaId;
    private boolean active;
    private Instant createdAt;

    public static UserResponse from(User u) {
        return UserResponse.builder()
                .id(u.getId())
                .name(u.getName())
                .socialName(u.getSocialName())
                .email(u.getEmail())
                .role(u.getRole())
                .cpf(u.getCpf())
                .phone(u.getPhone())
                .employerArenaId(u.getEmployerArenaId())
                .active(u.isActive())
                .createdAt(u.getCreatedAt())
                .build();
    }
}

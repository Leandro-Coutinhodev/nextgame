package com.nextgame.app.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.UUID;

/**
 * Entidade de usuário. Um único cadastro cobre os 4 papéis da plataforma:
 * CLIENT (jogador), ARENA_OWNER (dono de arena), EMPLOYEE (funcionário)
 * e SUPER_ADMIN (administrador da plataforma).
 */
@Entity
@Table(
    name = "users",
    indexes = {
        @Index(name = "idx_users_email", columnList = "email", unique = true),
        @Index(name = "idx_users_cpf", columnList = "cpf", unique = true),
        @Index(name = "idx_users_role", columnList = "role")
    }
)
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = "passwordHash")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @NotBlank
    @Size(max = 150)
    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Size(max = 150)
    @Column(name = "social_name", length = 150)
    private String socialName;

    @NotBlank
    @Email
    @Column(name = "email", nullable = false, unique = true, length = 254)
    private String email;

    /** Hash bcrypt — nunca exposto em nenhuma resposta. */
    @NotBlank
    @Column(name = "password_hash", nullable = false, length = 60)
    private String passwordHash;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 20)
    private Role role;

    /** Obrigatório para ARENA_OWNER e EMPLOYEE. */
    @Size(max = 14)
    @Column(name = "cpf", unique = true, length = 14)
    private String cpf;

    @Size(max = 20)
    @Column(name = "phone", length = 20)
    private String phone;

    /** Preenchido apenas quando role = EMPLOYEE. */
    @Column(name = "employer_arena_id")
    private UUID employerArenaId;

    @Builder.Default
    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public enum Role {
        CLIENT, ARENA_OWNER, EMPLOYEE, SUPER_ADMIN;

        public String authority() {
            return "ROLE_" + name();
        }
    }

    @Transient
    public String getDisplayName() {
        if (socialName != null && !socialName.isBlank()) return socialName;
        if (name == null) return "Usuário";
        int space = name.indexOf(' ');
        return space > 0 ? name.substring(0, space) : name;
    }
}

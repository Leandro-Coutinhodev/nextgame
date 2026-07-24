package com.nextgame.app.services;

import com.nextgame.app.dtos.ArenaDto.ArenaResponse;
import com.nextgame.app.dtos.DashboardDto.AdminStats;
import com.nextgame.app.dtos.UserResponse;
import com.nextgame.app.entities.Arena;
import com.nextgame.app.entities.User;
import com.nextgame.app.exceptions.ResourceNotFoundException;
import com.nextgame.app.repositories.ArenaRepository;
import com.nextgame.app.repositories.BookingRepository;
import com.nextgame.app.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final ArenaRepository arenaRepository;
    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;

    @Transactional(readOnly = true)
    public List<ArenaResponse> findArenasByStatus(Arena.Status status) {
        List<Arena> arenas = status != null
                ? arenaRepository.findByStatusOrderByCreatedAtDesc(status)
                : arenaRepository.findAll();
        return arenas.stream().map(ArenaResponse::from).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public com.nextgame.app.dtos.PageResponse<ArenaResponse> findArenasByStatusPaged(
            Arena.Status status, org.springframework.data.domain.Pageable pageable) {
        var page = status != null
                ? arenaRepository.findByStatusOrderByCreatedAtDesc(status, pageable)
                : arenaRepository.findAll(pageable);
        return com.nextgame.app.dtos.PageResponse.from(page, ArenaResponse::from);
    }

    @Transactional
    public ArenaResponse updateArenaStatus(java.util.UUID arenaId, Arena.Status status) {
        Arena arena = arenaRepository.findById(arenaId)
                .orElseThrow(() -> new ResourceNotFoundException("Arena não encontrada"));
        arena.setStatus(status);
        return ArenaResponse.from(arenaRepository.save(arena));
    }

    @Transactional(readOnly = true)
    public List<UserResponse> findUsers(User.Role role) {
        List<User> users = role != null
                ? userRepository.findByRoleOrderByCreatedAtDesc(role)
                : userRepository.findAll();
        return users.stream().map(UserResponse::from).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public com.nextgame.app.dtos.PageResponse<UserResponse> findUsersPaged(
            User.Role role, org.springframework.data.domain.Pageable pageable) {
        var page = role != null
                ? userRepository.findByRoleOrderByCreatedAtDesc(role, pageable)
                : userRepository.findAllByOrderByCreatedAtDesc(pageable);
        return com.nextgame.app.dtos.PageResponse.from(page, UserResponse::from);
    }

    /**
     * "Exclui" um usuário do sistema (soft-delete via active=false). Isso já é suficiente
     * para revogar o acesso imediatamente: o JwtAuthFilter para de autenticar o token dele
     * na próxima requisição, e o refresh de sessão também passa a ser rejeitado.
     *
     * Um admin nunca pode excluir a própria conta por esta via — evita que ele se
     * autoexclua e fique trancado fora do painel (ou sem nenhum admin restante).
     */
    @Transactional
    public void deleteUser(java.util.UUID targetId, User requester) {
        if (targetId.equals(requester.getId())) {
            throw new com.nextgame.app.exceptions.BadRequestException(
                    "Você não pode excluir sua própria conta.");
        }
        User target = userRepository.findById(targetId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));

        target.setActive(false);
        userRepository.save(target);
    }

    @Transactional(readOnly = true)
    public AdminStats stats() {
        Map<String, Long> byRole = new HashMap<>();
        for (User.Role role : User.Role.values()) {
            byRole.put(role.name(), userRepository.countByRole(role));
        }

        return AdminStats.builder()
                .totalUsers(userRepository.count())
                .totalArenas(arenaRepository.count())
                .approvedArenas(arenaRepository.countByStatus(Arena.Status.APPROVED))
                .pendingArenas(arenaRepository.countByStatus(Arena.Status.PENDING))
                .totalBookings(bookingRepository.count())
                .usersByRole(byRole)
                .build();
    }
}

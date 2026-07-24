package com.nextgame.app.services;

import com.nextgame.app.dtos.EmployeeDto.*;
import com.nextgame.app.dtos.UserResponse;
import com.nextgame.app.entities.Arena;
import com.nextgame.app.entities.User;
import com.nextgame.app.exceptions.BadRequestException;
import com.nextgame.app.exceptions.ForbiddenException;
import com.nextgame.app.exceptions.ResourceNotFoundException;
import com.nextgame.app.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ArenaService arenaService;

    @Transactional
    public UserResponse create(EmployeeRequest req, User owner) {
        Arena arena = arenaService.getOrThrow(req.getArenaId());
        if (!arena.getOwnerId().equals(owner.getId()) && owner.getRole() != User.Role.SUPER_ADMIN) {
            throw new ForbiddenException("Você não tem permissão sobre esta arena");
        }
        if (userRepository.existsByEmailIgnoreCase(req.getEmail())) {
            throw new BadRequestException("E-mail já cadastrado");
        }
        if (req.getCpf() != null && !req.getCpf().isBlank() && userRepository.existsByCpf(req.getCpf())) {
            throw new BadRequestException("CPF já cadastrado");
        }

        User employee = User.builder()
                .name(req.getName())
                .email(req.getEmail().toLowerCase())
                .passwordHash(passwordEncoder.encode(req.getPassword()))
                .cpf(req.getCpf())
                .phone(req.getPhone())
                .role(User.Role.EMPLOYEE)
                .employerArenaId(req.getArenaId())
                .active(true)
                .build();

        return UserResponse.from(userRepository.save(employee));
    }

    @Transactional(readOnly = true)
    public List<UserResponse> findByArena(UUID arenaId) {
        return userRepository.findAll().stream()
                .filter(u -> u.getRole() == User.Role.EMPLOYEE)
                .filter(u -> arenaId.equals(u.getEmployerArenaId()))
                .map(UserResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional
    public UserResponse assign(UUID employeeId, UUID arenaId, User owner) {
        User employee = getEmployeeOrThrow(employeeId);
        Arena arena = arenaService.getOrThrow(arenaId);
        if (!arena.getOwnerId().equals(owner.getId()) && owner.getRole() != User.Role.SUPER_ADMIN) {
            throw new ForbiddenException("Você não tem permissão sobre esta arena");
        }
        employee.setEmployerArenaId(arenaId);
        return UserResponse.from(userRepository.save(employee));
    }

    @Transactional
    public void deactivate(UUID employeeId, User owner) {
        User employee = getEmployeeOrThrow(employeeId);
        if (employee.getEmployerArenaId() != null) {
            Arena arena = arenaService.getOrThrow(employee.getEmployerArenaId());
            if (!arena.getOwnerId().equals(owner.getId()) && owner.getRole() != User.Role.SUPER_ADMIN) {
                throw new ForbiddenException("Você não tem permissão sobre este funcionário");
            }
        }
        employee.setActive(false);
        userRepository.save(employee);
    }

    private User getEmployeeOrThrow(UUID id) {
        User u = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Funcionário não encontrado"));
        if (u.getRole() != User.Role.EMPLOYEE) {
            throw new ResourceNotFoundException("Funcionário não encontrado");
        }
        return u;
    }
}

package com.nextgame.app.repositories;

import com.nextgame.app.entities.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByCpf(String cpf);

    List<User> findByRoleOrderByCreatedAtDesc(User.Role role);

    Page<User> findByRoleOrderByCreatedAtDesc(User.Role role, Pageable pageable);

    Page<User> findAllByOrderByCreatedAtDesc(Pageable pageable);

    long countByRole(User.Role role);
}

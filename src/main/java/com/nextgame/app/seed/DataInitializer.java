package com.nextgame.app.seed;

import com.nextgame.app.entities.User;
import com.nextgame.app.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Cria as 4 contas de demonstração exibidas na tela de login,
 * caso ainda não existam no banco.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        createIfAbsent("Administrador NextGame", "admin@nextgame.com", "admin123",
                User.Role.SUPER_ADMIN, null, null);

        createIfAbsent("Maria Proprietária", "dono@nextgame.com", "dono123",
                User.Role.ARENA_OWNER, "123.456.789-00", "(91) 99999-1111");

        createIfAbsent("Carlos Funcionário", "func@nextgame.com", "func123",
                User.Role.EMPLOYEE, "987.654.321-00", "(91) 99999-2222");

        createIfAbsent("João Cliente", "cliente@nextgame.com", "cliente123",
                User.Role.CLIENT, null, "(91) 99999-3333");
    }

    private void createIfAbsent(String name, String email, String password,
                                 User.Role role, String cpf, String phone) {
        if (userRepository.existsByEmailIgnoreCase(email)) return;

        User user = User.builder()
                .name(name)
                .email(email)
                .passwordHash(passwordEncoder.encode(password))
                .role(role)
                .cpf(cpf)
                .phone(phone)
                .active(true)
                .build();

        userRepository.save(user);
        log.info("👤 Usuário demo criado: {} / senha: {} ({})", email, password, role);
    }
}

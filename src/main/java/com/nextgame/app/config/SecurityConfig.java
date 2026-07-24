package com.nextgame.app.config;

import com.nextgame.app.security.JwtAuthFilter;
import com.nextgame.app.security.UserDetailsServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final UserDetailsServiceImpl userDetailsService;

    @Value("${app.cors.allowed-origins}")
    private String allowedOrigins;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // Estáticos e páginas públicas
                .requestMatchers(
                    "/", "/index.html", "/login", "/cadastro",
                    "/css/**", "/js/**", "/img/**", "/webjars/**", "/favicon.ico",
                    "/h2-console/**", "/actuator/health"
                ).permitAll()

                // API pública
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/api/public/**").permitAll()
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/files/serve/**").permitAll()
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/courts/by-arena/**").permitAll()

                // Páginas server-side públicas
                .requestMatchers("/arenas/**", "/arena/**", "/checkout/**").permitAll()

                // Cliente
                .requestMatchers(org.springframework.http.HttpMethod.POST, "/api/bookings").hasRole("CLIENT")
                .requestMatchers("/api/bookings/me").hasRole("CLIENT")
                .requestMatchers(org.springframework.http.HttpMethod.POST, "/api/bookings/*/pay-pix").hasRole("CLIENT")
                .requestMatchers(org.springframework.http.HttpMethod.POST, "/api/bookings/*/confirm-pix").hasRole("CLIENT")
                .requestMatchers(org.springframework.http.HttpMethod.PUT, "/api/bookings/*/reschedule")
                    .hasAnyRole("CLIENT", "EMPLOYEE", "ARENA_OWNER", "SUPER_ADMIN")
                .requestMatchers(org.springframework.http.HttpMethod.POST, "/api/reviews").hasRole("CLIENT")
                .requestMatchers("/minhas-reservas/**").hasRole("CLIENT")

                // Dono de arena
                .requestMatchers("/api/arenas/**").hasAnyRole("ARENA_OWNER", "SUPER_ADMIN")
                .requestMatchers(org.springframework.http.HttpMethod.POST, "/api/courts/**").hasAnyRole("ARENA_OWNER", "SUPER_ADMIN")
                .requestMatchers(org.springframework.http.HttpMethod.PUT, "/api/courts/**").hasAnyRole("ARENA_OWNER", "SUPER_ADMIN")
                .requestMatchers(org.springframework.http.HttpMethod.DELETE, "/api/courts/**").hasAnyRole("ARENA_OWNER", "SUPER_ADMIN")
                .requestMatchers("/api/employees/**").hasAnyRole("ARENA_OWNER", "SUPER_ADMIN")
                .requestMatchers("/api/dashboard/**").hasAnyRole("ARENA_OWNER", "SUPER_ADMIN")
                .requestMatchers("/dono/**").hasRole("ARENA_OWNER")

                // Funcionário
                .requestMatchers("/funcionario/**").hasRole("EMPLOYEE")

                // Bookings/incidents por arena — funcionário, dono e admin
                .requestMatchers("/api/bookings/by-arena/**").hasAnyRole("EMPLOYEE", "ARENA_OWNER", "SUPER_ADMIN")
                .requestMatchers(org.springframework.http.HttpMethod.PUT, "/api/bookings/*/status")
                    .hasAnyRole("CLIENT", "EMPLOYEE", "ARENA_OWNER", "SUPER_ADMIN")
                .requestMatchers("/api/incidents/**").hasAnyRole("EMPLOYEE", "ARENA_OWNER", "SUPER_ADMIN")

                // Super admin
                .requestMatchers("/admin/**").hasRole("SUPER_ADMIN")
                .requestMatchers("/api/admin/**").hasRole("SUPER_ADMIN")

                // Upload autenticado (qualquer papel logado)
                .requestMatchers(org.springframework.http.HttpMethod.POST, "/api/files/upload").authenticated()

                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        // Necessário para o console do H2 renderizar em <frame>
        http.headers(h -> h.frameOptions(fo -> fo.sameOrigin()));

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(Arrays.asList(allowedOrigins.split(",")));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}

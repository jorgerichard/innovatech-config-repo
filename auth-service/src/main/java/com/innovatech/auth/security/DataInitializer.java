package com.innovatech.auth.security;

import com.innovatech.auth.model.Usuario;
import com.innovatech.auth.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner createDefaultAdmin() {
        return args -> {
            if (usuarioRepository.existsByEmailIgnoreCase("admin@innovatech.cl")) {
                return;
            }

            usuarioRepository.save(Usuario.builder()
                    .nombre("Administrador Innovatech")
                    .email("admin@innovatech.cl")
                    .password(passwordEncoder.encode("Admin123"))
                    .rol("ROLE_ADMIN")
                    .activo(true)
                    .build());
        };
    }
}

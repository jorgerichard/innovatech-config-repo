package com.innovatech.auth.service;

import com.innovatech.auth.model.Usuario;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private static final String SECRET = "innovatech-auth-service-local-development-secret-key-2026";

    @Test
    void tokenValidoExponeEmailYRol() {
        JwtService jwtService = new JwtService(SECRET, 3600L);
        Usuario usuario = Usuario.builder()
                .id(10L)
                .nombre("QA Admin")
                .email("qa@innovatech.cl")
                .rol("ROLE_ADMIN")
                .build();

        String token = jwtService.generateToken(usuario);

        assertThat(jwtService.isValid(token)).isTrue();
        assertThat(jwtService.parseClaims(token).getSubject()).isEqualTo("qa@innovatech.cl");
        assertThat(jwtService.parseClaims(token).get("rol")).isEqualTo("ROLE_ADMIN");
    }
}

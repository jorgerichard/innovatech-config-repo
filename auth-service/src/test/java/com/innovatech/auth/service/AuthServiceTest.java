package com.innovatech.auth.service;

import com.innovatech.auth.dto.LoginRequest;
import com.innovatech.auth.dto.RegisterRequest;
import com.innovatech.auth.model.Usuario;
import com.innovatech.auth.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    UsuarioRepository usuarioRepository;

    @Mock
    PasswordEncoder passwordEncoder;

    @Mock
    JwtService jwtService;

    @InjectMocks
    AuthService authService;

    @Test
    void loginValidoGeneraTokenJwt() {
        Usuario usuario = Usuario.builder()
                .id(1L)
                .nombre("Administrador Innovatech")
                .email("admin@innovatech.cl")
                .password("hash")
                .rol("ROLE_ADMIN")
                .activo(true)
                .build();
        when(usuarioRepository.findByEmailIgnoreCase("admin@innovatech.cl")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("Admin123", "hash")).thenReturn(true);
        when(jwtService.generateToken(usuario)).thenReturn("jwt-token");
        when(jwtService.getExpirationSeconds()).thenReturn(86400L);

        var response = authService.login(new LoginRequest("admin@innovatech.cl", "Admin123"));

        assertThat(response.token()).isEqualTo("jwt-token");
        assertThat(response.email()).isEqualTo("admin@innovatech.cl");
        assertThat(response.rol()).isEqualTo("ROLE_ADMIN");
    }

    @Test
    void loginConPasswordIncorrectaBloqueaAcceso() {
        Usuario usuario = Usuario.builder()
                .email("admin@innovatech.cl")
                .password("hash")
                .activo(true)
                .build();
        when(usuarioRepository.findByEmailIgnoreCase("admin@innovatech.cl")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("mala", "hash")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(new LoginRequest("admin@innovatech.cl", "mala")))
                .isInstanceOf(BadCredentialsException.class)
                .hasMessageContaining("Credenciales invalidas");
    }

    @Test
    void registroRechazaEmailDuplicadoParaEvitarSuplantacion() {
        when(usuarioRepository.existsByEmailIgnoreCase("admin@innovatech.cl")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(new RegisterRequest("Admin", "admin@innovatech.cl", "Admin123")))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Ya existe un usuario");

        verify(usuarioRepository, never()).save(any());
    }
}

package com.innovatech.auth.service;

import com.innovatech.auth.dto.AuthResponse;
import com.innovatech.auth.dto.ForgotPasswordResponse;
import com.innovatech.auth.dto.LoginRequest;
import com.innovatech.auth.dto.RegisterRequest;
import com.innovatech.auth.dto.ResetPasswordRequest;
import com.innovatech.auth.dto.TokenValidationResponse;
import com.innovatech.auth.model.Usuario;
import com.innovatech.auth.repository.UsuarioRepository;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthResponse login(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(request.email())
                .orElseThrow(() -> new BadCredentialsException("Credenciales invalidas"));

        if (!usuario.isActivo() || !passwordEncoder.matches(request.password(), usuario.getPassword())) {
            throw new BadCredentialsException("Credenciales invalidas");
        }

        return toAuthResponse(usuario);
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (usuarioRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ResponseStatusException(CONFLICT, "Ya existe un usuario con ese email");
        }

        Usuario usuario = Usuario.builder()
                .nombre(request.nombre())
                .email(request.email().toLowerCase())
                .password(passwordEncoder.encode(request.password()))
                .rol("ROLE_USER")
                .activo(true)
                .build();

        return toAuthResponse(usuarioRepository.save(usuario));
    }

    @Transactional
    public ForgotPasswordResponse forgotPassword(String email) {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "No existe un usuario con ese email"));

        String resetToken = UUID.randomUUID().toString();
        usuario.setResetToken(resetToken);
        usuario.setResetTokenExpiraEn(LocalDateTime.now().plusMinutes(30));
        usuarioRepository.save(usuario);

        return new ForgotPasswordResponse(
                "Token generado. En produccion este token se envia por correo.",
                resetToken
        );
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        Usuario usuario = usuarioRepository.findByResetToken(request.resetToken())
                .orElseThrow(() -> new ResponseStatusException(BAD_REQUEST, "Token de recuperacion invalido"));

        if (usuario.getResetTokenExpiraEn() == null || usuario.getResetTokenExpiraEn().isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(BAD_REQUEST, "Token de recuperacion expirado");
        }

        usuario.setPassword(passwordEncoder.encode(request.newPassword()));
        usuario.setResetToken(null);
        usuario.setResetTokenExpiraEn(null);
        usuarioRepository.save(usuario);
    }

    public TokenValidationResponse validateToken(String token) {
        if (!jwtService.isValid(token)) {
            throw new ResponseStatusException(UNAUTHORIZED, "Token invalido o expirado");
        }

        Claims claims = jwtService.parseClaims(token);
        return new TokenValidationResponse(true, claims.getSubject(), String.valueOf(claims.get("rol")));
    }

    private AuthResponse toAuthResponse(Usuario usuario) {
        return new AuthResponse(
                jwtService.generateToken(usuario),
                "Bearer",
                jwtService.getExpirationSeconds(),
                usuario.getId(),
                usuario.getNombre(),
                usuario.getEmail(),
                usuario.getRol()
        );
    }
}

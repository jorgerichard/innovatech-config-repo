package com.innovatech.auth.controller;

import com.innovatech.auth.dto.AuthResponse;
import com.innovatech.auth.dto.ForgotPasswordRequest;
import com.innovatech.auth.dto.ForgotPasswordResponse;
import com.innovatech.auth.dto.LoginRequest;
import com.innovatech.auth.dto.RegisterRequest;
import com.innovatech.auth.dto.ResetPasswordRequest;
import com.innovatech.auth.dto.TokenValidationResponse;
import com.innovatech.auth.dto.ValidateTokenRequest;
import com.innovatech.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/register")
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/forgot-password")
    public ForgotPasswordResponse forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        return authService.forgotPassword(request.email());
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, String>> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request);
        return ResponseEntity.ok(Map.of("message", "Password actualizado correctamente"));
    }

    @PostMapping("/validate-token")
    public TokenValidationResponse validateToken(@Valid @RequestBody ValidateTokenRequest request) {
        return authService.validateToken(request.token());
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout() {
        return ResponseEntity.ok(Map.of("message", "Sesion cerrada. El frontend debe eliminar el token local."));
    }
}

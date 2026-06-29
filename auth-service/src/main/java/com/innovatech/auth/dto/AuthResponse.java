package com.innovatech.auth.dto;

public record AuthResponse(
        String token,
        String tokenType,
        Long expiresIn,
        Long userId,
        String nombre,
        String email,
        String rol
) {
}

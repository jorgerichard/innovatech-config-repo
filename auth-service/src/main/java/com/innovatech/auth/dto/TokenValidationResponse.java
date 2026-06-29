package com.innovatech.auth.dto;

public record TokenValidationResponse(
        boolean valid,
        String email,
        String rol
) {
}

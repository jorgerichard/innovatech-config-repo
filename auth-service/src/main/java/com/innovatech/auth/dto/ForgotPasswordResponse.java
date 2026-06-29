package com.innovatech.auth.dto;

public record ForgotPasswordResponse(
        String message,
        String resetToken
) {
}

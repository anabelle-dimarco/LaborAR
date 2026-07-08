package com.laborar.identity.dto;

/**
 * Respuesta de login/refresh: los tokens + datos básicos del usuario para el front.
 * Capa: dto (contrato).
 */
public record TokenResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn,
        UserResponse user
) {
}

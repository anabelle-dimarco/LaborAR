package com.laborar.identity.dto;

import jakarta.validation.constraints.NotBlank;

/** Pedido de renovación de access token. Capa: dto (contrato). */
public record RefreshRequest(
        @NotBlank String refreshToken
) {
}

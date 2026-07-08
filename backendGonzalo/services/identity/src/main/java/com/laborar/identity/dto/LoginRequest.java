package com.laborar.identity.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** Credenciales de login. Capa: dto (contrato). */
public record LoginRequest(
        @NotBlank @Email String email,
        @NotBlank String password
) {
}

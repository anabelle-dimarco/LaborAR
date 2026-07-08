package com.laborar.permissions.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

/**
 * Registro de un evento de recuperación de horas (lo hace el supervisor).
 * La fecha puede ser fin de semana. Quien registra sale del JWT. Capa: dto (contrato).
 */
public record RegisterRecoveryRequest(
        @NotNull(message = "Las horas son obligatorias")
        @Positive(message = "Las horas deben ser positivas")
        Integer horas,

        @NotNull(message = "La fecha de recuperación es obligatoria")
        LocalDate fecha
) {
}

package com.laborar.permissions.dto;

import java.time.LocalDate;
import java.util.UUID;

/** Evento de recuperación de horas (salida). Capa: dto (contrato). */
public record RecuperacionResponse(
        UUID id,
        LocalDate fecha,
        int horas,
        UUID registradoPorId
) {
}

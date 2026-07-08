package com.laborar.okrs.dto;

import java.time.LocalDate;
import java.util.UUID;

/** Período (salida). Capa: dto (contrato). */
public record PeriodResponse(
        UUID id,
        String nombre,
        String ciclo,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        boolean activo
) {
}

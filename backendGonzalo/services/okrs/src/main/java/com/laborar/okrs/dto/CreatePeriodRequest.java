package com.laborar.okrs.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

/** Alta de período. Capa: dto (contrato). */
public record CreatePeriodRequest(
        @NotBlank(message = "El nombre es obligatorio")
        String nombre,
        String ciclo,
        LocalDate fechaInicio,
        LocalDate fechaFin
) {
}

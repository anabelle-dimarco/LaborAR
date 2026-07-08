package com.laborar.okrs.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

/** Alta de evento del calendario. Capa: dto (contrato). */
public record CreateCalendarEventRequest(
        @NotBlank(message = "El título es obligatorio")
        String titulo,
        String descripcion,
        @NotNull(message = "La fecha es obligatoria")
        LocalDate fecha,
        LocalTime horaInicio,
        LocalTime horaFin,
        UUID taskId,
        UUID employeeId
) {
}

package com.laborar.okrs.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

/** Evento del calendario (salida). Capa: dto (contrato). */
public record CalendarEventResponse(
        UUID id,
        String titulo,
        String descripcion,
        LocalDate fecha,
        LocalTime horaInicio,
        LocalTime horaFin,
        UUID taskId,
        UUID employeeId
) {
}

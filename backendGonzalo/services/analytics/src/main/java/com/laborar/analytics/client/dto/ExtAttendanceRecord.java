package com.laborar.analytics.client.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

/** Registro de asistencia (subconjunto consumido de MS-2). */
public record ExtAttendanceRecord(
        UUID employeeId,
        LocalDate fecha,
        String estado,
        Integer totalMinutos,
        LocalTime horaEntrada
) {
}

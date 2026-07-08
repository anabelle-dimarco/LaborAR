package com.laborar.analytics.dto;

import java.time.LocalDate;

/** Reporte 2: Asistencia del día. Capa: dto (contrato). */
public record DayAttendanceResponse(
        LocalDate fecha,
        int total,
        int presentes,
        int ausentes,
        int tarde,
        int conPermiso,
        int sinMarcar
) {
}

package com.laborar.analytics.dto;

import java.util.UUID;

/** Reporte 4: asistencia mensual agregada por área. Capa: dto (contrato). */
public record AreaAttendanceRow(
        UUID areaId,
        String areaNombre,
        int empleados,
        long diasPresentes,
        long diasAusentes,
        double horasNetas
) {
}

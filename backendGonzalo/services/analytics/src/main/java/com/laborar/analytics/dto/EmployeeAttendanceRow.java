package com.laborar.analytics.dto;

import java.util.UUID;

/** Reportes 3 y 5: fila de asistencia mensual de un empleado. Capa: dto (contrato). */
public record EmployeeAttendanceRow(
        UUID employeeId,
        String nombreCompleto,
        String areaNombre,
        long diasPresentes,
        long diasTarde,
        long diasAusentes,
        long diasConPermiso,
        double horasNetas,
        double promedioHorasDia,
        long inconsistencias
) {
}

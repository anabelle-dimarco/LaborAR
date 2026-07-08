package com.laborar.permissions.dto;

import java.util.UUID;

/** Banco de días del empleado (salida). Capa: dto (contrato). */
public record LeaveBalanceResponse(
        UUID employeeId,
        int anio,
        int diasTotalAnual,
        int diasConsumidos,
        int diasDisponibles
) {
}

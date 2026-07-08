package com.laborar.analytics.dto;

import java.util.UUID;

/** Reporte 7: horas extra de un empleado (trabajadas vs objetivo semanal). Capa: dto (contrato). */
public record OvertimeRow(
        UUID employeeId,
        String nombreCompleto,
        double horasTrabajadas,
        double objetivoHoras,
        double horasExtra
) {
}

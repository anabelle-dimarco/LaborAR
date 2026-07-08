package com.laborar.attendance.dto;

import java.util.List;
import java.util.UUID;

/** Horario mensual del empleado (salida). Capa: dto (contrato). */
public record WorkScheduleResponse(
        UUID id,
        UUID employeeId,
        int anio,
        int mes,
        String zonaHoraria,
        int toleranciaMin,
        List<WorkScheduleDayResponse> dias
) {
}

package com.laborar.attendance.dto;

/**
 * Edición parcial de la metadata del horario mensual (tolerancia, zona horaria).
 * Solo se aplican los campos no nulos (semántica PATCH). Capa: dto (contrato).
 */
public record UpdateWorkScheduleRequest(
        Integer toleranciaMin,
        String zonaHoraria
) {
}

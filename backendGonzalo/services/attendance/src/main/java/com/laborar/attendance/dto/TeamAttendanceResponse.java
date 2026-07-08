package com.laborar.attendance.dto;

import com.laborar.attendance.model.enums.EstadoAsistencia;

import java.time.LocalTime;
import java.util.UUID;

/** Estado de asistencia de un empleado del equipo en una fecha. Capa: dto (contrato). */
public record TeamAttendanceResponse(
        UUID employeeId,
        EstadoAsistencia estado,
        LocalTime horaEntrada,
        LocalTime horaSalida,
        Integer totalMinutos
) {
}

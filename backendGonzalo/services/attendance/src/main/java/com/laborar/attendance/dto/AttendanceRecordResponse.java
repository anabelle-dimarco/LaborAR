package com.laborar.attendance.dto;

import com.laborar.attendance.model.enums.EstadoAsistencia;
import com.laborar.attendance.model.enums.FuenteMarca;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

/** Registro de fichaje del día (salida). Capa: dto (contrato). */
public record AttendanceRecordResponse(
        UUID id,
        UUID employeeId,
        LocalDate fecha,
        LocalTime horaEntrada,
        FuenteMarca fuenteEntrada,
        LocalTime horaSalida,
        FuenteMarca fuenteSalida,
        Integer totalMinutos,
        EstadoAsistencia estado,
        String observaciones,
        String justificacion,
        List<AttendanceBreakResponse> breaks
) {
}

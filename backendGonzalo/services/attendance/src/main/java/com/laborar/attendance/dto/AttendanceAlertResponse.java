package com.laborar.attendance.dto;

import com.laborar.attendance.model.enums.EstadoAlerta;
import com.laborar.attendance.model.enums.TipoAlerta;

import java.time.LocalDate;
import java.util.UUID;

/** Alerta de irregularidad (salida). Capa: dto (contrato). */
public record AttendanceAlertResponse(
        UUID id,
        UUID employeeId,
        TipoAlerta tipo,
        LocalDate fecha,
        String detalle,
        String justificacion,
        EstadoAlerta estado,
        UUID attendanceRecordId
) {
}

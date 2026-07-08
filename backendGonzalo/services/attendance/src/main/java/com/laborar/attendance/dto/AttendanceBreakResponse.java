package com.laborar.attendance.dto;

import com.laborar.attendance.model.enums.TipoBreak;

import java.time.LocalTime;
import java.util.UUID;

/** Break de la jornada (salida). Capa: dto (contrato). */
public record AttendanceBreakResponse(
        UUID id,
        TipoBreak tipo,
        LocalTime inicio,
        LocalTime fin
) {
}

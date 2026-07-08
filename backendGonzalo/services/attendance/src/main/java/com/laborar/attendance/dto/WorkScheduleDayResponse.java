package com.laborar.attendance.dto;

import com.laborar.attendance.model.enums.MotivoDia;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

/** Día del horario mensual (salida). Capa: dto (contrato). */
public record WorkScheduleDayResponse(
        UUID id,
        LocalDate fecha,
        boolean esLaborable,
        LocalTime horaEntrada,
        LocalTime horaSalida,
        MotivoDia motivo
) {
}

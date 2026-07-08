package com.laborar.attendance.dto;

import com.laborar.attendance.model.enums.MotivoDia;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Un día del horario mensual a crear. Capa: dto (contrato).
 * Si {@code esLaborable} es false (feriado/franco), las horas pueden ir nulas.
 */
public record CreateWorkScheduleDayRequest(
        @NotNull(message = "La fecha es obligatoria")
        LocalDate fecha,

        @NotNull(message = "esLaborable es obligatorio")
        Boolean esLaborable,

        LocalTime horaEntrada,

        LocalTime horaSalida,

        MotivoDia motivo
) {
}

package com.laborar.attendance.dto;

import com.laborar.attendance.model.enums.MotivoDia;
import jakarta.validation.constraints.NotNull;

import java.time.LocalTime;

/**
 * Crea o reemplaza un día del horario (editar el calendario sobre la marcha). Capa: dto (contrato).
 * Semántica PUT: el body representa el estado deseado completo del día.
 */
public record UpsertWorkScheduleDayRequest(
        @NotNull(message = "esLaborable es obligatorio")
        Boolean esLaborable,

        LocalTime horaEntrada,

        LocalTime horaSalida,

        MotivoDia motivo
) {
}

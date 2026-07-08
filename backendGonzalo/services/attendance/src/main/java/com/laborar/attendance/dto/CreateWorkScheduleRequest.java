package com.laborar.attendance.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

/**
 * Alta del horario mensual de un empleado (lo carga RRHH). Capa: dto (contrato).
 */
public record CreateWorkScheduleRequest(
        @NotNull(message = "employeeId es obligatorio")
        UUID employeeId,

        @NotNull(message = "El año es obligatorio")
        Integer anio,

        @NotNull(message = "El mes es obligatorio")
        @Min(value = 1, message = "Mes entre 1 y 12")
        @Max(value = 12, message = "Mes entre 1 y 12")
        Integer mes,

        @NotBlank(message = "La zona horaria es obligatoria")
        String zonaHoraria,

        /** Opcional: si no se envía, se usa 30 min. */
        Integer toleranciaMin,

        @NotEmpty(message = "Debe incluir al menos un día")
        @Valid
        List<CreateWorkScheduleDayRequest> dias
) {
}

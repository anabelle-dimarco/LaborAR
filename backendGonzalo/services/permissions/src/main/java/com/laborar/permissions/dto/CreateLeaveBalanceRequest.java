package com.laborar.permissions.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.util.UUID;

/** Alta/seteo del banco de días de un empleado para un año (RRHH). Capa: dto (contrato). */
public record CreateLeaveBalanceRequest(
        @NotNull(message = "employeeId es obligatorio")
        UUID employeeId,

        @NotNull(message = "El año es obligatorio")
        Integer anio,

        @NotNull(message = "Los días totales son obligatorios")
        @PositiveOrZero(message = "Los días totales no pueden ser negativos")
        Integer diasTotalAnual
) {
}

package com.laborar.okrs.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/** Avance de un objetivo dentro del check-in. Capa: dto (contrato). */
public record CheckInItemRequest(
        @NotNull(message = "objectiveId es obligatorio")
        UUID objectiveId,

        @NotNull(message = "El progreso es obligatorio")
        @Min(value = 0, message = "El progreso va de 0 a 100")
        @Max(value = 100, message = "El progreso va de 0 a 100")
        Integer progreso
) {
}

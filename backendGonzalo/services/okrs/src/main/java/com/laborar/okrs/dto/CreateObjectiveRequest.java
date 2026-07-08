package com.laborar.okrs.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/** Alta de objetivo (OKR). Capa: dto (contrato). */
public record CreateObjectiveRequest(
        @NotBlank(message = "El título es obligatorio")
        String titulo,
        String descripcion,
        @NotNull(message = "El ownerId (encargado) es obligatorio")
        UUID ownerId,
        @NotNull(message = "El periodId es obligatorio")
        UUID periodId
) {
}

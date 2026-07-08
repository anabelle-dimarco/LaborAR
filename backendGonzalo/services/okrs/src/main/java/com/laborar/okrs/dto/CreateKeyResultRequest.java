package com.laborar.okrs.dto;

import jakarta.validation.constraints.NotBlank;

/** Alta de key result. Capa: dto (contrato). */
public record CreateKeyResultRequest(
        @NotBlank(message = "El título es obligatorio")
        String titulo,
        String descripcion,
        Integer progreso
) {
}

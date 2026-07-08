package com.laborar.okrs.dto;

import java.util.UUID;

/** Key result (salida). Capa: dto (contrato). */
public record KeyResultResponse(
        UUID id,
        String titulo,
        String descripcion,
        Integer progreso
) {
}

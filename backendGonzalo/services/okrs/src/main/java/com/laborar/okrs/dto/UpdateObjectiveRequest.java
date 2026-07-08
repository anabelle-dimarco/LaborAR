package com.laborar.okrs.dto;

import java.util.UUID;

/** Edición parcial de objetivo (solo campos no nulos). Capa: dto (contrato). */
public record UpdateObjectiveRequest(
        String titulo,
        String descripcion,
        UUID ownerId
) {
}

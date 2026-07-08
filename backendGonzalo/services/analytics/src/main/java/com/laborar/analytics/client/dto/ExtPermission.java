package com.laborar.analytics.client.dto;

import java.util.UUID;

/** Solicitud de permiso (subconjunto consumido de MS-3). */
public record ExtPermission(
        UUID id,
        UUID employeeId,
        String tipoNombre,
        String estado,
        String duracion,
        Integer horasARecuperar,
        Integer horasRecuperadas,
        Integer diasConsumidos
) {
}

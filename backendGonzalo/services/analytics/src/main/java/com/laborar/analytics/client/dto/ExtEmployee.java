package com.laborar.analytics.client.dto;

import java.util.UUID;

/** Empleado (subconjunto consumido de MS-1). */
public record ExtEmployee(
        UUID id,
        String nombreCompleto,
        String cargo,
        UUID areaId,
        String areaNombre,
        String supervisorNombre,
        String modalidad,
        String estado,
        Integer horasSemanales
) {
}

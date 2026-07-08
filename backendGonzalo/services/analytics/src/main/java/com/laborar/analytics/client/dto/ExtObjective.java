package com.laborar.analytics.client.dto;

import java.util.UUID;

/** Objetivo (subconjunto consumido de MS-4). */
public record ExtObjective(
        UUID id,
        String titulo,
        UUID ownerId,
        int progreso,
        String estadoSalud,
        UUID periodId
) {
}

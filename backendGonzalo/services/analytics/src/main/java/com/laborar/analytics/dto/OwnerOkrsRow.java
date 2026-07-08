package com.laborar.analytics.dto;

import java.util.UUID;

/** Reporte 13: OKRs agrupados por owner/área (vista dirección). Capa: dto (contrato). */
public record OwnerOkrsRow(
        UUID ownerId,
        String nombreCompleto,
        String areaNombre,
        long cantidad,
        double promedioProgreso
) {
}

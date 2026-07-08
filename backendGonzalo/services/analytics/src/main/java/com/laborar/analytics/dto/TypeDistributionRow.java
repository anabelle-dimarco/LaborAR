package com.laborar.analytics.dto;

/** Reporte 10: distribución de permisos por tipo. Capa: dto (contrato). */
public record TypeDistributionRow(
        String tipo,
        long cantidad,
        double porcentaje
) {
}

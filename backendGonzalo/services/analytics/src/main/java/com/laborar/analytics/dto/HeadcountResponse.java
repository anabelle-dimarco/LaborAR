package com.laborar.analytics.dto;

import java.util.Map;

/** Reporte 17: headcount (total y distribuciones). Capa: dto (contrato). */
public record HeadcountResponse(
        long total,
        long activos,
        long inactivos,
        Map<String, Long> porArea,
        Map<String, Long> porModalidad
) {
}

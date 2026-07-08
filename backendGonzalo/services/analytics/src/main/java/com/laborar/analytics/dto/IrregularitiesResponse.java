package com.laborar.analytics.dto;

import java.util.Map;

/** Reporte 8: irregularidades (alertas) por tipo y estado. Capa: dto (contrato). */
public record IrregularitiesResponse(
        long total,
        Map<String, Long> porTipo,
        Map<String, Long> porEstado
) {
}

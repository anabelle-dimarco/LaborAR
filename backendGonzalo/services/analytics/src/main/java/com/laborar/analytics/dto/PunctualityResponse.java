package com.laborar.analytics.dto;

import java.util.Map;

/** Reporte 6: puntualidad general y por área (% a tiempo). Capa: dto (contrato). */
public record PunctualityResponse(
        double general,
        Map<String, Double> porArea
) {
}

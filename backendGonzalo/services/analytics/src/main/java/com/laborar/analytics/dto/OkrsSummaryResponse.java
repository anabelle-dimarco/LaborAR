package com.laborar.analytics.dto;

/** Reporte 12: consolidado de OKRs. Capa: dto (contrato). */
public record OkrsSummaryResponse(
        long total,
        double promedioProgreso,
        long saludables,
        long precaucion,
        long enRiesgo,
        double tasaCompletitud
) {
}

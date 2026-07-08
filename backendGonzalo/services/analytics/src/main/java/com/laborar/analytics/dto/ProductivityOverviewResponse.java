package com.laborar.analytics.dto;

/** Reporte 16: panel de productividad general (KPIs globales). Capa: dto (contrato). */
public record ProductivityOverviewResponse(
        double puntualidadGeneral,
        long permisosTotales,
        double cumplimientoOkrs
) {
}

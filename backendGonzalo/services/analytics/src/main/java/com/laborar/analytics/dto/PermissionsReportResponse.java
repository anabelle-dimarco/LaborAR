package com.laborar.analytics.dto;

/** Reporte 9: KPIs de permisos. Capa: dto (contrato). */
public record PermissionsReportResponse(
        long total,
        long pendientes,
        long aprobados,
        long rechazados,
        long horasTotalesARecuperar,
        long horasTotalesRecuperadas
) {
}

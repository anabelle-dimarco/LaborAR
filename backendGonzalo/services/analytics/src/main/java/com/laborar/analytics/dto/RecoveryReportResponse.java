package com.laborar.analytics.dto;

/** Reporte 11: estado de recuperación de horas. Capa: dto (contrato). */
public record RecoveryReportResponse(
        long permisosRecuperables,
        long horasARecuperar,
        long horasRecuperadas,
        double porcentaje,
        long completos,
        long enProceso,
        long sinRecuperar
) {
}

package com.laborar.analytics.dto;

/** Reporte 14: resumen de tareas (espejo de MS-4). Capa: dto (contrato). */
public record TaskSummaryResponse(
        long total,
        long completadas,
        long proximasAVencer,
        long bloqueadas
) {
}

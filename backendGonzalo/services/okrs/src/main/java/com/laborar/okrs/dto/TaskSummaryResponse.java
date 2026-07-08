package com.laborar.okrs.dto;

/** Resumen operativo de tareas (conteo liviano). Capa: dto (contrato). */
public record TaskSummaryResponse(
        long total,
        long completadas,
        long proximasAVencer,
        long bloqueadas
) {
}

package com.laborar.analytics.dto;

/** Reporte 1: Dashboard general (KPIs combinados). Capa: dto (contrato). */
public record DashboardResponse(
        int asistenciaHoyPresentes,
        int asistenciaHoyTotal,
        double okrsPromedioProgreso,
        long okrsSaludables,
        long okrsTotal,
        long permisosPendientes,
        long tareasTotal,
        long tareasBloqueadas,
        long alertasActivas
) {
}

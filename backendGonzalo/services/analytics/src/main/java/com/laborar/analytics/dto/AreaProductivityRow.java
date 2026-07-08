package com.laborar.analytics.dto;

import java.util.UUID;

/** Reporte 15: productividad por área (tabla "Detalle de Departamentos"). Capa: dto (contrato). */
public record AreaProductivityRow(
        UUID areaId,
        String areaNombre,
        int empleados,
        double puntualidad,
        double asistencia,
        double cumplimientoOkrs,
        String estado
) {
}

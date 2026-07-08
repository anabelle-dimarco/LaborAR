package com.laborar.attendance.dto;

import java.time.LocalDate;

/** Resumen del día del equipo (total/presentes/ausentes/con permiso). Capa: dto (contrato). */
public record TeamSummaryResponse(
        LocalDate fecha,
        int total,
        int presentes,
        int ausentes,
        int conPermiso,
        int sinMarcar
) {
}

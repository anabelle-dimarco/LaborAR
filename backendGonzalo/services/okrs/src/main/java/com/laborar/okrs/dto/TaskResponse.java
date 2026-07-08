package com.laborar.okrs.dto;

import com.laborar.okrs.model.enums.EstadoTarea;
import com.laborar.okrs.model.enums.Prioridad;

import java.time.LocalDate;
import java.util.UUID;

/** Tarea (salida). Capa: dto (contrato). */
public record TaskResponse(
        UUID id,
        String titulo,
        String descripcion,
        UUID assigneeId,
        UUID objectiveId,
        String objectiveTitulo,
        EstadoTarea estado,
        Prioridad prioridad,
        LocalDate fechaLimite
) {
}

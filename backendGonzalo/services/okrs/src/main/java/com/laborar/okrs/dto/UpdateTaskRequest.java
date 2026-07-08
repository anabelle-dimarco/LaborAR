package com.laborar.okrs.dto;

import com.laborar.okrs.model.enums.EstadoTarea;
import com.laborar.okrs.model.enums.Prioridad;

import java.time.LocalDate;
import java.util.UUID;

/** Edición parcial de tarea (solo campos no nulos). Capa: dto (contrato). */
public record UpdateTaskRequest(
        String titulo,
        String descripcion,
        UUID assigneeId,
        EstadoTarea estado,
        Prioridad prioridad,
        LocalDate fechaLimite
) {
}

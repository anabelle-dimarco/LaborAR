package com.laborar.okrs.dto;

import com.laborar.okrs.model.enums.EstadoTarea;
import com.laborar.okrs.model.enums.Prioridad;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

/** Alta de tarea. Capa: dto (contrato). */
public record CreateTaskRequest(
        @NotBlank(message = "El título es obligatorio")
        String titulo,
        String descripcion,
        @NotNull(message = "El assigneeId (responsable) es obligatorio")
        UUID assigneeId,
        @NotNull(message = "El objectiveId es obligatorio")
        UUID objectiveId,
        EstadoTarea estado,
        Prioridad prioridad,
        LocalDate fechaLimite
) {
}

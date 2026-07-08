package com.laborar.okrs.dto;

import com.laborar.okrs.model.enums.EstadoSalud;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/** Objetivo (salida). Capa: dto (contrato). */
public record ObjectiveResponse(
        UUID id,
        String titulo,
        String descripcion,
        UUID ownerId,
        UUID periodId,
        String periodNombre,
        int progreso,
        EstadoSalud estadoSalud,
        OffsetDateTime ultimaActualizacion,
        List<KeyResultResponse> keyResults
) {
}

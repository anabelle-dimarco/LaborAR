package com.laborar.okrs.dto;

import java.util.UUID;

/** Avance de un objetivo en un check-in (salida). Capa: dto (contrato). */
public record CheckInItemResponse(
        UUID objectiveId,
        String objectiveTitulo,
        int progreso
) {
}

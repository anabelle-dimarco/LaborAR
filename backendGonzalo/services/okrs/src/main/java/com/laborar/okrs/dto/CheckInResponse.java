package com.laborar.okrs.dto;

import com.laborar.okrs.model.enums.EstadoCheckIn;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Check-in (salida). Capa: dto (contrato). */
public record CheckInResponse(
        UUID id,
        UUID autorId,
        LocalDate fecha,
        String victorias,
        String impedimentos,
        String comentariosGerencia,
        boolean solicitaApoyo,
        EstadoCheckIn estado,
        List<CheckInItemResponse> items
) {
}

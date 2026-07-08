package com.laborar.okrs.dto;

import com.laborar.okrs.model.enums.EstadoCheckIn;
import jakarta.validation.Valid;

import java.time.LocalDate;
import java.util.List;

/**
 * Check-in semanal. Si {@code estado} = ENVIADO, aplica el progreso a los objetivos. Capa: dto (contrato).
 * El autor sale del JWT, no del body.
 */
public record CreateCheckInRequest(
        /** Si no viene, se usa hoy. */
        LocalDate fecha,

        String victorias,
        String impedimentos,
        String comentariosGerencia,
        boolean solicitaApoyo,

        /** BORRADOR (default) o ENVIADO. */
        EstadoCheckIn estado,

        @Valid
        List<CheckInItemRequest> items
) {
}

package com.laborar.permissions.dto;

import com.laborar.permissions.model.enums.DuracionPermiso;
import com.laborar.permissions.model.enums.EstadoPermiso;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/** Solicitud de permiso (salida). Capa: dto (contrato). */
public record PermissionResponse(
        UUID id,
        UUID employeeId,
        UUID tipoId,
        String tipoNombre,
        DuracionPermiso duracion,
        LocalDate fechaDesde,
        LocalDate fechaHasta,
        Integer horasSolicitadas,
        String detalles,
        Integer horasARecuperar,
        int horasRecuperadas,
        Integer diasConsumidos,
        EstadoPermiso estado,
        UUID aprobadorId,
        String motivoRechazo,
        UUID adjuntoDocumentId,
        OffsetDateTime fechaEmision,
        List<RecuperacionResponse> recuperaciones
) {
}

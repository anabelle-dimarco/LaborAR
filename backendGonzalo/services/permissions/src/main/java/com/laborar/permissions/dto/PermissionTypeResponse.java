package com.laborar.permissions.dto;

import java.util.UUID;

/** Tipo de permiso del catálogo (salida). Capa: dto (contrato). */
public record PermissionTypeResponse(
        UUID id,
        String nombre,
        boolean consumeDias,
        boolean recuperable,
        boolean requiereAdjunto,
        boolean autoAprobable
) {
}

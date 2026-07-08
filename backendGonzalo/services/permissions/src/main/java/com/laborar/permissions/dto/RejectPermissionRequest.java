package com.laborar.permissions.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Rechazo de un permiso (supervisor). El motivo es obligatorio; el aprobador sale del JWT.
 * Capa: dto (contrato).
 */
public record RejectPermissionRequest(
        @NotBlank(message = "El motivo del rechazo es obligatorio")
        String motivo
) {
}

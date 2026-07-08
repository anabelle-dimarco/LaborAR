package com.laborar.attendance.dto;

import com.laborar.attendance.model.enums.TipoBreak;

/**
 * Inicio de un break. Capa: dto (contrato). Si no se envía tipo, se asume ALMUERZO.
 * El empleado sale del JWT (RN-A2), no del body.
 */
public record BreakStartRequest(
        TipoBreak tipo
) {
}

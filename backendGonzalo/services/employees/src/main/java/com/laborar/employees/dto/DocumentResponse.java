package com.laborar.employees.dto;

import com.laborar.employees.model.enums.FormatoDocumento;
import com.laborar.employees.model.enums.TipoDocumento;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * DTO de salida de un documento del empleado.
 * Capa: dto (contrato).
 */
public record DocumentResponse(
        UUID id,
        UUID employeeId,
        TipoDocumento tipo,
        String nombreArchivo,
        FormatoDocumento formato,
        String downloadUrl,
        OffsetDateTime fechaCarga
) {
}

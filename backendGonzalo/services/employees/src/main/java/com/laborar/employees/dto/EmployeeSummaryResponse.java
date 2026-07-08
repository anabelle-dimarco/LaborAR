package com.laborar.employees.dto;

import com.laborar.employees.model.enums.EstadoEmpleado;
import com.laborar.employees.model.enums.Modalidad;

import java.util.UUID;

/**
 * DTO de salida reducido para el listado/directorio y para consumo de MS-5 (analytics).
 * Capa: dto (contrato).
 */
public record EmployeeSummaryResponse(
        UUID id,
        String nombreCompleto,
        String cargo,
        UUID areaId,
        String areaNombre,
        String supervisorNombre,
        Modalidad modalidad,
        EstadoEmpleado estado,
        Integer horasSemanales,
        String fotoUrl
) {
}

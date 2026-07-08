package com.laborar.employees.dto;

import com.laborar.employees.model.enums.AreaNivel;

import java.util.List;
import java.util.UUID;

/**
 * Nodo del organigrama (estructura anidada para el "Organigrama Interactivo").
 * Capa: dto (contrato).
 */
public record OrgChartNodeResponse(
        UUID id,
        String nombre,
        AreaNivel nivel,
        String descripcion,
        UUID liderEmpleadoId,
        List<OrgChartNodeResponse> hijos
) {
}

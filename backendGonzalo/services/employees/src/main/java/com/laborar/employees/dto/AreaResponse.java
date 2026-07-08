package com.laborar.employees.dto;

import com.laborar.employees.model.enums.AreaNivel;

import java.util.UUID;

/**
 * DTO de salida de un área (para selects/filtros).
 * Capa: dto (contrato).
 */
public record AreaResponse(
        UUID id,
        String nombre,
        UUID parentId,
        AreaNivel nivel,
        String descripcion
) {
}

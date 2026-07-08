package com.laborar.employees.service;

import com.laborar.employees.dto.AreaResponse;
import com.laborar.employees.dto.OrgChartNodeResponse;

import java.util.List;

/**
 * Casos de uso de áreas y organigrama.
 * Capa: service (aplicación / negocio).
 */
public interface AreaService {

    /** Catálogo plano de áreas (para selects/filtros). */
    List<AreaResponse> findAll();

    /** Organigrama jerárquico (árbol anidado desde las áreas raíz). */
    List<OrgChartNodeResponse> getOrgChart();
}

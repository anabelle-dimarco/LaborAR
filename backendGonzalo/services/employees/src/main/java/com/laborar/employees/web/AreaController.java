package com.laborar.employees.web;

import com.laborar.employees.dto.AreaResponse;
import com.laborar.employees.dto.OrgChartNodeResponse;
import com.laborar.employees.service.AreaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Endpoints REST de áreas y organigrama (§3.3 del blueprint).
 * Capa: web (presentación).
 */
@RestController
@RequestMapping("/api/v1")
public class AreaController {

    private final AreaService areaService;

    public AreaController(AreaService areaService) {
        this.areaService = areaService;
    }

    /** GET /api/v1/areas — catálogo plano para selects/filtros. */
    @GetMapping("/areas")
    public List<AreaResponse> getAreas() {
        return areaService.findAll();
    }

    /** GET /api/v1/org-chart — estructura jerárquica completa. */
    @GetMapping("/org-chart")
    public List<OrgChartNodeResponse> getOrgChart() {
        return areaService.getOrgChart();
    }
}

package com.laborar.permissions.web;

import com.laborar.permissions.dto.PermissionTypeResponse;
import com.laborar.permissions.service.PermissionTypeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Endpoints del catálogo de tipos de permiso (§3.5). Capa: web (presentación).
 */
@RestController
@RequestMapping("/api/v1/permissions")
public class PermissionTypeController {

    private final PermissionTypeService typeService;

    public PermissionTypeController(PermissionTypeService typeService) {
        this.typeService = typeService;
    }

    /** GET /api/v1/permissions/types — para el select del formulario. */
    @GetMapping("/types")
    public List<PermissionTypeResponse> types() {
        return typeService.listarActivos();
    }
}

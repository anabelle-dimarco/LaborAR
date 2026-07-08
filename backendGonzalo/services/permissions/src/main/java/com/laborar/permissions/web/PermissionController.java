package com.laborar.permissions.web;

import com.laborar.permissions.dto.CreatePermissionRequest;
import com.laborar.permissions.dto.PageResponse;
import com.laborar.permissions.dto.PermissionResponse;
import com.laborar.permissions.dto.RegisterRecoveryRequest;
import com.laborar.permissions.dto.RejectPermissionRequest;
import com.laborar.permissions.model.enums.EstadoPermiso;
import com.laborar.permissions.security.CurrentUser;
import com.laborar.permissions.service.PermissionService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Endpoints de solicitudes de permiso (§3.5). Capa: web (presentación).
 * El solicitante y el aprobador salen del JWT, nunca del body. Aprobar/rechazar: supervisor/RRHH.
 */
@RestController
@RequestMapping("/api/v1/permissions")
public class PermissionController {

    private final PermissionService permissionService;

    public PermissionController(PermissionService permissionService) {
        this.permissionService = permissionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ASESOR','SUPERVISOR','RRHH')")
    public PermissionResponse solicitar(@Valid @RequestBody CreatePermissionRequest request) {
        return permissionService.solicitar(CurrentUser.requireEmployeeId(), request);
    }

    /** GET /api/v1/permissions/me — mis solicitudes (empleado del token). */
    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('ASESOR','SUPERVISOR','RRHH')")
    public PageResponse<PermissionResponse> misSolicitudes(Pageable pageable) {
        return permissionService.misSolicitudes(CurrentUser.requireEmployeeId(), pageable);
    }

    /** GET /api/v1/permissions?estado=&search= — bandeja del supervisor/RRHH. */
    @GetMapping
    @PreAuthorize("hasAnyRole('SUPERVISOR','RRHH','DIRECCION')")
    public PageResponse<PermissionResponse> bandeja(
            @RequestParam(required = false) EstadoPermiso estado,
            @RequestParam(required = false) String search,
            Pageable pageable) {
        return permissionService.bandeja(estado, search, pageable);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ASESOR','SUPERVISOR','RRHH','DIRECCION')")
    public PermissionResponse getById(@PathVariable UUID id) {
        PermissionResponse response = permissionService.getById(id);
        CurrentUser.assertOwnEmployeeIfAsesor(response.employeeId());   // 🟦 el asesor solo su solicitud
        return response;
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('SUPERVISOR','RRHH')")
    public PermissionResponse aprobar(@PathVariable UUID id) {
        return permissionService.aprobar(id, CurrentUser.employeeId());
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('SUPERVISOR','RRHH')")
    public PermissionResponse rechazar(@PathVariable UUID id,
                                       @Valid @RequestBody RejectPermissionRequest request) {
        return permissionService.rechazar(id, CurrentUser.employeeId(), request.motivo());
    }

    @PostMapping("/{id}/recovery")
    @PreAuthorize("hasAnyRole('SUPERVISOR','RRHH')")
    public PermissionResponse registrarRecuperacion(@PathVariable UUID id,
                                                     @Valid @RequestBody RegisterRecoveryRequest request) {
        return permissionService.registrarRecuperacion(id, request, CurrentUser.employeeId());
    }
}

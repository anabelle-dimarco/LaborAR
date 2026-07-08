package com.laborar.permissions.service;

import com.laborar.permissions.dto.CreatePermissionRequest;
import com.laborar.permissions.dto.PageResponse;
import com.laborar.permissions.dto.PermissionResponse;
import com.laborar.permissions.dto.RegisterRecoveryRequest;
import com.laborar.permissions.model.enums.EstadoPermiso;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

/** Casos de uso de las solicitudes de permiso. Capa: service (aplicación / negocio). */
public interface PermissionService {

    PermissionResponse solicitar(UUID employeeId, CreatePermissionRequest request);

    PageResponse<PermissionResponse> misSolicitudes(UUID employeeId, Pageable pageable);

    PageResponse<PermissionResponse> bandeja(EstadoPermiso estado, String search, Pageable pageable);

    PermissionResponse getById(UUID id);

    PermissionResponse aprobar(UUID id, UUID aprobadorId);

    PermissionResponse rechazar(UUID id, UUID aprobadorId, String motivo);

    PermissionResponse registrarRecuperacion(UUID id, RegisterRecoveryRequest request, UUID registradoPorId);
}

package com.laborar.permissions.mapper;

import com.laborar.permissions.dto.LeaveBalanceResponse;
import com.laborar.permissions.dto.PermissionResponse;
import com.laborar.permissions.dto.PermissionTypeResponse;
import com.laborar.permissions.dto.RecuperacionResponse;
import com.laborar.permissions.model.LeaveBalance;
import com.laborar.permissions.model.PermissionRequest;
import com.laborar.permissions.model.PermissionType;
import com.laborar.permissions.model.RecuperacionHoras;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Conversión entidades → DTOs de salida del módulo de permisos.
 * Capa: mapper (conversión).
 */
@Mapper(componentModel = "spring")
public interface PermissionMapper {

    @Mapping(target = "tipoId", source = "tipo.id")
    @Mapping(target = "tipoNombre", source = "tipo.nombre")
    @Mapping(target = "fechaEmision", source = "createdAt")
    PermissionResponse toResponse(PermissionRequest request);

    PermissionTypeResponse toTypeResponse(PermissionType type);

    LeaveBalanceResponse toBalanceResponse(LeaveBalance balance);

    RecuperacionResponse toRecuperacionResponse(RecuperacionHoras recuperacion);
}

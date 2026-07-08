package com.laborar.permissions.service;

import com.laborar.permissions.dto.PermissionTypeResponse;

import java.util.List;

/** Casos de uso del catálogo de tipos. Capa: service (aplicación / negocio). */
public interface PermissionTypeService {

    List<PermissionTypeResponse> listarActivos();
}

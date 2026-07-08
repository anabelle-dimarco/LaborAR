package com.laborar.permissions.service.impl;

import com.laborar.permissions.dto.PermissionTypeResponse;
import com.laborar.permissions.mapper.PermissionMapper;
import com.laborar.permissions.repository.PermissionTypeRepository;
import com.laborar.permissions.service.PermissionTypeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Implementación del catálogo de tipos. Capa: service (aplicación / negocio). */
@Service
public class PermissionTypeServiceImpl implements PermissionTypeService {

    private final PermissionTypeRepository typeRepository;
    private final PermissionMapper mapper;

    public PermissionTypeServiceImpl(PermissionTypeRepository typeRepository, PermissionMapper mapper) {
        this.typeRepository = typeRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PermissionTypeResponse> listarActivos() {
        return typeRepository.findByActivoTrueOrderByNombre().stream()
                .map(mapper::toTypeResponse)
                .toList();
    }
}

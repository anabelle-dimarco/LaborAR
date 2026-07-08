package com.laborar.permissions.repository;

import com.laborar.permissions.model.PermissionType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/** Acceso a datos del catálogo de tipos. Capa: repository (persistencia). */
public interface PermissionTypeRepository extends JpaRepository<PermissionType, UUID> {

    List<PermissionType> findByActivoTrueOrderByNombre();
}

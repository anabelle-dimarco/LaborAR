package com.laborar.permissions.repository;

import com.laborar.permissions.model.PermissionRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

/** Acceso a datos de las solicitudes. Capa: repository (persistencia). */
public interface PermissionRequestRepository
        extends JpaRepository<PermissionRequest, UUID>, JpaSpecificationExecutor<PermissionRequest> {

    Page<PermissionRequest> findByEmployeeIdOrderByCreatedAtDesc(UUID employeeId, Pageable pageable);
}

package com.laborar.employees.repository;

import com.laborar.employees.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

/**
 * Acceso a datos de {@link Employee}.
 * {@link JpaSpecificationExecutor} habilita los filtros dinámicos (área, supervisor, estado, búsqueda).
 * Capa: repository (persistencia).
 */
public interface EmployeeRepository
        extends JpaRepository<Employee, UUID>, JpaSpecificationExecutor<Employee> {

    boolean existsByLegajo(String legajo);

    boolean existsByEmail(String email);
}

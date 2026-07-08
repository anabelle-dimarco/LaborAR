package com.laborar.permissions.repository;

import com.laborar.permissions.model.LeaveBalance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/** Acceso a datos del banco de días. Capa: repository (persistencia). */
public interface LeaveBalanceRepository extends JpaRepository<LeaveBalance, UUID> {

    Optional<LeaveBalance> findByEmployeeIdAndAnio(UUID employeeId, int anio);

    boolean existsByEmployeeIdAndAnio(UUID employeeId, int anio);
}

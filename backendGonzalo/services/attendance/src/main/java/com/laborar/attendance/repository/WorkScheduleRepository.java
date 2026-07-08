package com.laborar.attendance.repository;

import com.laborar.attendance.model.WorkSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * Acceso a datos de {@link WorkSchedule}. Capa: repository (persistencia).
 */
public interface WorkScheduleRepository extends JpaRepository<WorkSchedule, UUID> {

    Optional<WorkSchedule> findByEmployeeIdAndAnioAndMes(UUID employeeId, int anio, int mes);

    boolean existsByEmployeeIdAndAnioAndMes(UUID employeeId, int anio, int mes);
}

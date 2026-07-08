package com.laborar.attendance.repository;

import com.laborar.attendance.model.WorkScheduleDay;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Acceso a datos de {@link WorkScheduleDay}. Capa: repository (persistencia).
 */
public interface WorkScheduleDayRepository extends JpaRepository<WorkScheduleDay, UUID> {

    Optional<WorkScheduleDay> findByWorkScheduleIdAndFecha(UUID workScheduleId, LocalDate fecha);

    /** Días laborables de una fecha (para detectar ausencias sin permiso). */
    List<WorkScheduleDay> findByFechaAndEsLaborableTrue(LocalDate fecha);
}

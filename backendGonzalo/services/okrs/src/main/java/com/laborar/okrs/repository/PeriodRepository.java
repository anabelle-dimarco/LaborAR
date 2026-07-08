package com.laborar.okrs.repository;

import com.laborar.okrs.model.Period;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/** Acceso a datos de {@link Period}. Capa: repository (persistencia). */
public interface PeriodRepository extends JpaRepository<Period, UUID> {
    List<Period> findByActivoTrueOrderByFechaInicioDesc();
}

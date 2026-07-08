package com.laborar.okrs.repository;

import com.laborar.okrs.model.CalendarEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Acceso a datos de {@link CalendarEvent}. Capa: repository (persistencia). */
public interface CalendarEventRepository extends JpaRepository<CalendarEvent, UUID> {

    List<CalendarEvent> findByFechaBetweenOrderByFechaAscHoraInicioAsc(LocalDate desde, LocalDate hasta);

    List<CalendarEvent> findByEmployeeIdAndFechaBetweenOrderByFechaAscHoraInicioAsc(
            UUID employeeId, LocalDate desde, LocalDate hasta);
}

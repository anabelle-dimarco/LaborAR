package com.laborar.attendance.repository;

import com.laborar.attendance.model.AttendanceRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Acceso a datos de {@link AttendanceRecord}. Capa: repository (persistencia).
 */
public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecord, UUID> {

    Optional<AttendanceRecord> findByEmployeeIdAndFecha(UUID employeeId, LocalDate fecha);

    Page<AttendanceRecord> findByEmployeeIdAndFechaBetween(
            UUID employeeId, LocalDate desde, LocalDate hasta, Pageable pageable);

    /** Registros de un día para un conjunto de empleados (vista de equipo). */
    List<AttendanceRecord> findByFechaAndEmployeeIdIn(LocalDate fecha, Collection<UUID> employeeIds);

    /** Registros en un rango de fechas (todos los empleados) — bulk para MS-5 analytics. */
    List<AttendanceRecord> findByFechaBetween(LocalDate desde, LocalDate hasta);

    /** Registros de un empleado en un rango (bulk, sin paginar). */
    List<AttendanceRecord> findByEmployeeIdAndFechaBetween(UUID employeeId, LocalDate desde, LocalDate hasta);

    /** Registros con entrada pero sin salida en una fecha (regla de alerta ENTRADA_SIN_SALIDA). */
    List<AttendanceRecord> findByFechaAndHoraEntradaIsNotNullAndHoraSalidaIsNull(LocalDate fecha);
}

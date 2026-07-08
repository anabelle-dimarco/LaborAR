package com.laborar.attendance.repository;

import com.laborar.attendance.model.AttendanceBreak;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * Acceso a datos de {@link AttendanceBreak}. Capa: repository (persistencia).
 */
public interface AttendanceBreakRepository extends JpaRepository<AttendanceBreak, UUID> {

    /** Break abierto (sin fin) del registro del día, si existe. */
    Optional<AttendanceBreak> findByAttendanceRecordIdAndFinIsNull(UUID attendanceRecordId);
}

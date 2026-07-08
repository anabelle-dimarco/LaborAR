package com.laborar.attendance.service;

import com.laborar.attendance.dto.AttendanceRecordResponse;
import com.laborar.attendance.dto.PageResponse;
import com.laborar.attendance.model.enums.TipoBreak;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Casos de uso del fichaje (entrada/salida/breaks) y consulta propia.
 * Capa: service (aplicación / negocio).
 */
public interface AttendanceService {

    AttendanceRecordResponse checkIn(UUID employeeId);

    AttendanceRecordResponse checkOut(UUID employeeId);

    AttendanceRecordResponse startBreak(UUID employeeId, TipoBreak tipo);

    AttendanceRecordResponse endBreak(UUID employeeId);

    AttendanceRecordResponse getToday(UUID employeeId);

    /** Registros en un rango (bulk, para MS-5). Si employeeId es null, trae todos. */
    java.util.List<AttendanceRecordResponse> getRecords(java.time.LocalDate desde,
                                                        java.time.LocalDate hasta,
                                                        UUID employeeId);

    PageResponse<AttendanceRecordResponse> getHistory(
            UUID employeeId, LocalDate desde, LocalDate hasta, Pageable pageable);
}

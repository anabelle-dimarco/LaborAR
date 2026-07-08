package com.laborar.attendance.web;

import com.laborar.attendance.dto.AttendanceRecordResponse;
import com.laborar.attendance.dto.BreakStartRequest;
import com.laborar.attendance.dto.PageResponse;
import com.laborar.attendance.security.CurrentUser;
import com.laborar.attendance.service.AttendanceService;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Endpoints REST de fichaje (§3.4 del blueprint).
 * Capa: web (presentación). RN-A2: la identidad (empleado) y la hora las pone el backend desde el JWT;
 * el cliente nunca envía su propio {@code employeeId}. Dirección no ficha (no tiene legajo operativo).
 */
@RestController
@RequestMapping("/api/v1/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @PostMapping("/check-in")
    @PreAuthorize("hasAnyRole('ASESOR','SUPERVISOR','RRHH')")
    public AttendanceRecordResponse checkIn() {
        return attendanceService.checkIn(CurrentUser.requireEmployeeId());
    }

    @PostMapping("/check-out")
    @PreAuthorize("hasAnyRole('ASESOR','SUPERVISOR','RRHH')")
    public AttendanceRecordResponse checkOut() {
        return attendanceService.checkOut(CurrentUser.requireEmployeeId());
    }

    @PostMapping("/break/start")
    @PreAuthorize("hasAnyRole('ASESOR','SUPERVISOR','RRHH')")
    public AttendanceRecordResponse startBreak(@RequestBody(required = false) BreakStartRequest request) {
        return attendanceService.startBreak(CurrentUser.requireEmployeeId(),
                request != null ? request.tipo() : null);
    }

    @PostMapping("/break/end")
    @PreAuthorize("hasAnyRole('ASESOR','SUPERVISOR','RRHH')")
    public AttendanceRecordResponse endBreak() {
        return attendanceService.endBreak(CurrentUser.requireEmployeeId());
    }

    @GetMapping("/me/today")
    @PreAuthorize("hasAnyRole('ASESOR','SUPERVISOR','RRHH')")
    public AttendanceRecordResponse getToday() {
        return attendanceService.getToday(CurrentUser.requireEmployeeId());
    }

    /** GET /api/v1/attendance/records?from=&to=&employeeId= — bulk para MS-5 analytics (supervisor/rrhh/dirección). */
    @GetMapping("/records")
    @PreAuthorize("hasAnyRole('SUPERVISOR','RRHH','DIRECCION')")
    public java.util.List<AttendanceRecordResponse> getRecords(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) UUID employeeId) {
        return attendanceService.getRecords(from, to, employeeId);
    }

    /** GET /api/v1/attendance/me?desde=&hasta=&page=&size= — historial propio (empleado del token). */
    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('ASESOR','SUPERVISOR','RRHH')")
    public PageResponse<AttendanceRecordResponse> getHistory(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            Pageable pageable) {
        return attendanceService.getHistory(CurrentUser.requireEmployeeId(), desde, hasta, pageable);
    }
}

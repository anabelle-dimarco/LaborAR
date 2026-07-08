package com.laborar.attendance.web;

import com.laborar.attendance.dto.AttendanceRecordResponse;
import com.laborar.attendance.dto.ManualAttendanceRequest;
import com.laborar.attendance.dto.TeamAttendanceResponse;
import com.laborar.attendance.dto.TeamSummaryResponse;
import com.laborar.attendance.service.AttendanceAdminService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

/**
 * Endpoints de supervisión/RRHH: vista de equipo y carga manual (§3.4 del blueprint).
 * Capa: web (presentación).
 *
 * <p>La lista de {@code employeeIds} del equipo se pasa por parámetro (temporal): cuando exista auth,
 * se resolverá por el supervisor del JWT contra MS-1.
 */
@RestController
@RequestMapping("/api/v1/attendance")
public class AttendanceAdminController {

    private final AttendanceAdminService adminService;

    public AttendanceAdminController(AttendanceAdminService adminService) {
        this.adminService = adminService;
    }

    /** GET /api/v1/attendance/team?date=&employeeIds=id1,id2 */
    @GetMapping("/team")
    @PreAuthorize("hasAnyRole('SUPERVISOR','RRHH','DIRECCION')")
    public List<TeamAttendanceResponse> getTeam(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam List<UUID> employeeIds) {
        return adminService.getTeam(hoyPorDefecto(date), employeeIds);
    }

    /** GET /api/v1/attendance/team/summary?date=&employeeIds=id1,id2 */
    @GetMapping("/team/summary")
    @PreAuthorize("hasAnyRole('SUPERVISOR','RRHH','DIRECCION')")
    public TeamSummaryResponse getTeamSummary(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam List<UUID> employeeIds) {
        return adminService.getTeamSummary(hoyPorDefecto(date), employeeIds);
    }

    /** POST /api/v1/attendance/manual — carga/corrección manual de RRHH. */
    @PostMapping("/manual")
    @PreAuthorize("hasRole('RRHH')")
    public AttendanceRecordResponse cargarManual(@Valid @RequestBody ManualAttendanceRequest request) {
        return adminService.cargarManual(request);
    }

    private LocalDate hoyPorDefecto(LocalDate date) {
        return date != null ? date : LocalDate.now(ZoneOffset.UTC);
    }
}

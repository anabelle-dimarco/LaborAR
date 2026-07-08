package com.laborar.attendance.service;

import com.laborar.attendance.dto.AttendanceRecordResponse;
import com.laborar.attendance.dto.ManualAttendanceRequest;
import com.laborar.attendance.dto.TeamAttendanceResponse;
import com.laborar.attendance.dto.TeamSummaryResponse;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Operaciones de supervisión/RRHH: vista de equipo y carga manual.
 * Capa: service (aplicación / negocio).
 */
public interface AttendanceAdminService {

    List<TeamAttendanceResponse> getTeam(LocalDate fecha, List<UUID> employeeIds);

    TeamSummaryResponse getTeamSummary(LocalDate fecha, List<UUID> employeeIds);

    AttendanceRecordResponse cargarManual(ManualAttendanceRequest request);
}

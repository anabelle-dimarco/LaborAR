package com.laborar.analytics.service.impl;

import com.laborar.analytics.client.AttendanceClient;
import com.laborar.analytics.client.EmployeesClient;
import com.laborar.analytics.client.PermissionsClient;
import com.laborar.analytics.client.dto.ExtEmployee;
import com.laborar.analytics.dto.DashboardResponse;
import com.laborar.analytics.dto.DayAttendanceResponse;
import com.laborar.analytics.dto.HeadcountResponse;
import com.laborar.analytics.dto.OkrsSummaryResponse;
import com.laborar.analytics.dto.TaskSummaryResponse;
import com.laborar.analytics.service.AttendanceReportService;
import com.laborar.analytics.service.OkrsReportService;
import com.laborar.analytics.service.OverviewReportService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Implementación del dashboard general y el headcount. Reutiliza los reportes de asistencia y OKRs.
 * Capa: service (aplicación / negocio).
 */
@Service
public class OverviewReportServiceImpl implements OverviewReportService {

    private final AttendanceReportService attendanceReportService;
    private final OkrsReportService okrsReportService;
    private final PermissionsClient permissionsClient;
    private final AttendanceClient attendanceClient;
    private final EmployeesClient employeesClient;

    public OverviewReportServiceImpl(AttendanceReportService attendanceReportService,
                                     OkrsReportService okrsReportService,
                                     PermissionsClient permissionsClient,
                                     AttendanceClient attendanceClient,
                                     EmployeesClient employeesClient) {
        this.attendanceReportService = attendanceReportService;
        this.okrsReportService = okrsReportService;
        this.permissionsClient = permissionsClient;
        this.attendanceClient = attendanceClient;
        this.employeesClient = employeesClient;
    }

    @Override
    public DashboardResponse dashboard() {
        DayAttendanceResponse dia = attendanceReportService.asistenciaDelDia(LocalDate.now(ZoneOffset.UTC));
        OkrsSummaryResponse okrs = okrsReportService.consolidado();
        TaskSummaryResponse tareas = okrsReportService.resumenTareas();
        long permisosPendientes = permissionsClient.all().stream()
                .filter(p -> "PENDIENTE".equals(p.estado())).count();
        long alertasActivas = attendanceClient.alerts(null, "ACTIVA").size();

        return new DashboardResponse(
                dia.presentes(), dia.total(),
                okrs.promedioProgreso(), okrs.saludables(), okrs.total(),
                permisosPendientes,
                tareas.total(), tareas.bloqueadas(),
                alertasActivas);
    }

    @Override
    public HeadcountResponse headcount() {
        var empleados = employeesClient.all();
        long activos = empleados.stream().filter(e -> "ACTIVO".equals(e.estado())).count();
        long inactivos = empleados.size() - activos;
        Map<String, Long> porArea = empleados.stream().collect(Collectors.groupingBy(
                e -> e.areaNombre() != null ? e.areaNombre() : "Sin área", LinkedHashMap::new, Collectors.counting()));
        Map<String, Long> porModalidad = empleados.stream().collect(Collectors.groupingBy(
                e -> e.modalidad() != null ? e.modalidad() : "Sin definir", LinkedHashMap::new, Collectors.counting()));
        return new HeadcountResponse(empleados.size(), activos, inactivos, porArea, porModalidad);
    }
}

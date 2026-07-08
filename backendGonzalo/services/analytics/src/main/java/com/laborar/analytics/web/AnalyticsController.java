package com.laborar.analytics.web;

import com.laborar.analytics.dto.AreaAttendanceRow;
import com.laborar.analytics.dto.AreaProductivityRow;
import com.laborar.analytics.dto.DashboardResponse;
import com.laborar.analytics.dto.DayAttendanceResponse;
import com.laborar.analytics.dto.EmployeeAttendanceRow;
import com.laborar.analytics.dto.HeadcountResponse;
import com.laborar.analytics.dto.IrregularitiesResponse;
import com.laborar.analytics.dto.OkrsSummaryResponse;
import com.laborar.analytics.dto.OvertimeRow;
import com.laborar.analytics.dto.OwnerOkrsRow;
import com.laborar.analytics.dto.PermissionsReportResponse;
import com.laborar.analytics.dto.ProductivityOverviewResponse;
import com.laborar.analytics.dto.PunctualityResponse;
import com.laborar.analytics.dto.RecoveryReportResponse;
import com.laborar.analytics.dto.TaskSummaryResponse;
import com.laborar.analytics.dto.TypeDistributionRow;
import com.laborar.analytics.service.AttendanceReportService;
import com.laborar.analytics.service.OkrsReportService;
import com.laborar.analytics.service.OverviewReportService;
import com.laborar.analytics.service.PermissionsReportService;
import com.laborar.analytics.service.ProductivityReportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

/**
 * Endpoints de reportes/KPIs (§3.7 del blueprint). Capa: web (presentación).
 * Los meses por defecto son el mes en curso; el día por defecto es hoy.
 */
@RestController
@RequestMapping("/api/v1/analytics")
@PreAuthorize("hasAnyRole('RRHH','DIRECCION')")   // reportes consolidados globales: RRHH y Dirección
public class AnalyticsController {

    private final OverviewReportService overviewService;
    private final AttendanceReportService attendanceService;
    private final PermissionsReportService permissionsService;
    private final OkrsReportService okrsService;
    private final ProductivityReportService productivityService;

    public AnalyticsController(OverviewReportService overviewService,
                              AttendanceReportService attendanceService,
                              PermissionsReportService permissionsService,
                              OkrsReportService okrsService,
                              ProductivityReportService productivityService) {
        this.overviewService = overviewService;
        this.attendanceService = attendanceService;
        this.permissionsService = permissionsService;
        this.okrsService = okrsService;
        this.productivityService = productivityService;
    }

    // ---------- Dashboard / Headcount ----------
    @GetMapping("/dashboard")
    public DashboardResponse dashboard() {
        return overviewService.dashboard();
    }

    @GetMapping("/headcount")
    public HeadcountResponse headcount() {
        return overviewService.headcount();
    }

    // ---------- Asistencia ----------
    @GetMapping("/attendance/day")
    public DayAttendanceResponse asistenciaDia(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return attendanceService.asistenciaDelDia(date != null ? date : LocalDate.now(ZoneOffset.UTC));
    }

    @GetMapping("/attendance/monthly")
    public List<EmployeeAttendanceRow> mensualPorEmpleado(@RequestParam(required = false) Integer anio,
                                                          @RequestParam(required = false) Integer mes) {
        return attendanceService.mensualPorEmpleado(anio(anio), mes(mes));
    }

    @GetMapping("/attendance/monthly/by-area")
    public List<AreaAttendanceRow> mensualPorArea(@RequestParam(required = false) Integer anio,
                                                  @RequestParam(required = false) Integer mes) {
        return attendanceService.mensualPorArea(anio(anio), mes(mes));
    }

    @GetMapping("/attendance/employee/{id}")
    public EmployeeAttendanceRow detalleEmpleado(@PathVariable UUID id,
                                                 @RequestParam(required = false) Integer anio,
                                                 @RequestParam(required = false) Integer mes) {
        return attendanceService.detalleEmpleado(id, anio(anio), mes(mes));
    }

    @GetMapping("/attendance/punctuality")
    public PunctualityResponse puntualidad(@RequestParam(required = false) Integer anio,
                                           @RequestParam(required = false) Integer mes) {
        return attendanceService.puntualidad(anio(anio), mes(mes));
    }

    @GetMapping("/attendance/overtime")
    public List<OvertimeRow> horasExtra(@RequestParam(required = false) Integer anio,
                                        @RequestParam(required = false) Integer mes) {
        return attendanceService.horasExtra(anio(anio), mes(mes));
    }

    @GetMapping("/attendance/irregularities")
    public IrregularitiesResponse irregularidades() {
        return attendanceService.irregularidades();
    }

    // ---------- Permisos ----------
    @GetMapping("/permissions")
    public PermissionsReportResponse permisos() {
        return permissionsService.resumen();
    }

    @GetMapping("/permissions/by-type")
    public List<TypeDistributionRow> permisosPorTipo() {
        return permissionsService.distribucionPorTipo();
    }

    @GetMapping("/permissions/recovery")
    public RecoveryReportResponse recuperacion() {
        return permissionsService.recuperacion();
    }

    // ---------- OKRs / Tareas ----------
    @GetMapping("/okrs")
    public OkrsSummaryResponse okrs() {
        return okrsService.consolidado();
    }

    @GetMapping("/okrs/by-owner")
    public List<OwnerOkrsRow> okrsPorOwner() {
        return okrsService.porOwner();
    }

    @GetMapping("/tasks")
    public TaskSummaryResponse tareas() {
        return okrsService.resumenTareas();
    }

    // ---------- Productividad ----------
    @GetMapping("/productivity")
    public List<AreaProductivityRow> productividad() {
        return productivityService.porArea();
    }

    @GetMapping("/productivity/overview")
    public ProductivityOverviewResponse productividadOverview() {
        return productivityService.overview();
    }

    // ---------- helpers de defaults ----------
    private int anio(Integer anio) {
        return anio != null ? anio : LocalDate.now(ZoneOffset.UTC).getYear();
    }

    private int mes(Integer mes) {
        return mes != null ? mes : LocalDate.now(ZoneOffset.UTC).getMonthValue();
    }
}

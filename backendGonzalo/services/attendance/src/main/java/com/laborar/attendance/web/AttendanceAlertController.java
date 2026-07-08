package com.laborar.attendance.web;

import com.laborar.attendance.dto.AttendanceAlertResponse;
import com.laborar.attendance.model.enums.EstadoAlerta;
import com.laborar.attendance.model.enums.TipoAlerta;
import com.laborar.attendance.service.AttendanceAlertService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Endpoints de alertas de irregularidad (§3.4 del blueprint).
 * Capa: web (presentación).
 */
@RestController
@RequestMapping("/api/v1/attendance/alerts")
public class AttendanceAlertController {

    private final AttendanceAlertService alertService;

    public AttendanceAlertController(AttendanceAlertService alertService) {
        this.alertService = alertService;
    }

    /** GET /api/v1/attendance/alerts?tipo=&estado= */
    @GetMapping
    @PreAuthorize("hasAnyRole('SUPERVISOR','RRHH','DIRECCION')")
    public List<AttendanceAlertResponse> listar(
            @RequestParam(required = false) TipoAlerta tipo,
            @RequestParam(required = false) EstadoAlerta estado) {
        return alertService.listar(tipo, estado);
    }

    /**
     * POST /api/v1/attendance/alerts/run?date= — ejecuta el motor de detección para una fecha.
     * (También corre solo, diario, por el scheduler.)
     */
    @PostMapping("/run")
    @PreAuthorize("hasRole('RRHH')")
    public Map<String, Object> run(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        LocalDate fecha = date != null ? date : LocalDate.now(ZoneOffset.UTC).minusDays(1);
        int generadas = alertService.generarAlertas(fecha);
        return Map.of("fecha", fecha, "alertasGeneradas", generadas);
    }

    @PostMapping("/{id}/review")
    @PreAuthorize("hasAnyRole('SUPERVISOR','RRHH')")
    public AttendanceAlertResponse revisar(@PathVariable UUID id) {
        return alertService.revisar(id);
    }

    @PostMapping("/{id}/request-justification")
    @PreAuthorize("hasAnyRole('SUPERVISOR','RRHH')")
    public AttendanceAlertResponse solicitarJustificacion(@PathVariable UUID id) {
        return alertService.solicitarJustificacion(id);
    }
}

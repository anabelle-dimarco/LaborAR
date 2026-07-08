package com.laborar.attendance.web;

import com.laborar.attendance.dto.CreateWorkScheduleRequest;
import com.laborar.attendance.dto.UpdateWorkScheduleRequest;
import com.laborar.attendance.dto.UpsertWorkScheduleDayRequest;
import com.laborar.attendance.dto.WorkScheduleDayResponse;
import com.laborar.attendance.dto.WorkScheduleResponse;
import com.laborar.attendance.security.CurrentUser;
import com.laborar.attendance.service.WorkScheduleService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Endpoints REST del horario mensual (§3.4 del blueprint).
 * Capa: web (presentación).
 */
@RestController
@RequestMapping("/api/v1/schedules")
public class WorkScheduleController {

    private final WorkScheduleService workScheduleService;

    public WorkScheduleController(WorkScheduleService workScheduleService) {
        this.workScheduleService = workScheduleService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('RRHH')")
    public WorkScheduleResponse create(@Valid @RequestBody CreateWorkScheduleRequest request) {
        return workScheduleService.create(request);
    }

    /** GET /api/v1/schedules/employee/{id}?anio=&mes= — el asesor solo ve el suyo. */
    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('ASESOR','SUPERVISOR','RRHH','DIRECCION')")
    public WorkScheduleResponse getByEmployeeAndMonth(@PathVariable UUID employeeId,
                                                      @RequestParam int anio,
                                                      @RequestParam int mes) {
        CurrentUser.assertOwnEmployeeIfAsesor(employeeId);
        return workScheduleService.getByEmployeeAndMonth(employeeId, anio, mes);
    }

    /** PATCH /api/v1/schedules/{scheduleId} — edita tolerancia / zona horaria. */
    @PatchMapping("/{scheduleId}")
    @PreAuthorize("hasRole('RRHH')")
    public WorkScheduleResponse updateSchedule(@PathVariable UUID scheduleId,
                                               @Valid @RequestBody UpdateWorkScheduleRequest request) {
        return workScheduleService.updateSchedule(scheduleId, request);
    }

    /**
     * PUT /api/v1/schedules/employee/{id}/days/{fecha} — crea o edita un día del calendario
     * sobre la marcha (laborable, horas, motivo). {@code fecha} en formato ISO (YYYY-MM-DD).
     */
    @PutMapping("/employee/{employeeId}/days/{fecha}")
    @PreAuthorize("hasAnyRole('SUPERVISOR','RRHH')")
    public WorkScheduleDayResponse upsertDay(
            @PathVariable UUID employeeId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @Valid @RequestBody UpsertWorkScheduleDayRequest request) {
        return workScheduleService.upsertDay(employeeId, fecha, request);
    }
}

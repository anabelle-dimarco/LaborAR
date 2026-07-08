package com.laborar.okrs.web;

import com.laborar.okrs.dto.CalendarEventResponse;
import com.laborar.okrs.dto.CreateCalendarEventRequest;
import com.laborar.okrs.security.CurrentUser;
import com.laborar.okrs.service.CalendarService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

/** Endpoints del calendario de tareas. Capa: web (presentación). */
@RestController
@RequestMapping("/api/v1/calendar")
public class CalendarController {

    private final CalendarService calendarService;

    public CalendarController(CalendarService calendarService) {
        this.calendarService = calendarService;
    }

    /** GET /api/v1/calendar?from=&to=&employeeId= (from/to por defecto: mes en curso). */
    @GetMapping
    @PreAuthorize("hasAnyRole('ASESOR','SUPERVISOR','RRHH','DIRECCION')")
    public List<CalendarEventResponse> listar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) UUID employeeId) {
        LocalDate hoy = LocalDate.now(ZoneOffset.UTC);
        LocalDate desde = from != null ? from : hoy.withDayOfMonth(1);
        LocalDate hasta = to != null ? to : hoy.plusMonths(1).withDayOfMonth(1).minusDays(1);
        UUID scoped = CurrentUser.isAsesor() ? CurrentUser.requireEmployeeId() : employeeId;
        return calendarService.listar(desde, hasta, scoped);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ASESOR','SUPERVISOR')")
    public CalendarEventResponse crear(@Valid @RequestBody CreateCalendarEventRequest request) {
        return calendarService.crear(request);
    }
}

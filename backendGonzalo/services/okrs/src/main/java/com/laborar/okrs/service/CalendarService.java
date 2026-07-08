package com.laborar.okrs.service;

import com.laborar.okrs.dto.CalendarEventResponse;
import com.laborar.okrs.dto.CreateCalendarEventRequest;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Casos de uso del calendario de tareas. Capa: service (aplicación / negocio). */
public interface CalendarService {

    CalendarEventResponse crear(CreateCalendarEventRequest request);

    List<CalendarEventResponse> listar(LocalDate desde, LocalDate hasta, UUID employeeId);
}

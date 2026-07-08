package com.laborar.okrs.service.impl;

import com.laborar.okrs.dto.CalendarEventResponse;
import com.laborar.okrs.dto.CreateCalendarEventRequest;
import com.laborar.okrs.mapper.OkrsMapper;
import com.laborar.okrs.model.CalendarEvent;
import com.laborar.okrs.repository.CalendarEventRepository;
import com.laborar.okrs.service.CalendarService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Implementación del calendario. Capa: service (aplicación / negocio). */
@Service
public class CalendarServiceImpl implements CalendarService {

    private final CalendarEventRepository calendarRepository;
    private final OkrsMapper mapper;

    public CalendarServiceImpl(CalendarEventRepository calendarRepository, OkrsMapper mapper) {
        this.calendarRepository = calendarRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public CalendarEventResponse crear(CreateCalendarEventRequest req) {
        CalendarEvent e = new CalendarEvent();
        e.setTitulo(req.titulo());
        e.setDescripcion(req.descripcion());
        e.setFecha(req.fecha());
        e.setHoraInicio(req.horaInicio());
        e.setHoraFin(req.horaFin());
        e.setTaskId(req.taskId());
        e.setEmployeeId(req.employeeId());
        return mapper.toCalendarEventResponse(calendarRepository.save(e));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CalendarEventResponse> listar(LocalDate desde, LocalDate hasta, UUID employeeId) {
        List<CalendarEvent> eventos = employeeId != null
                ? calendarRepository.findByEmployeeIdAndFechaBetweenOrderByFechaAscHoraInicioAsc(employeeId, desde, hasta)
                : calendarRepository.findByFechaBetweenOrderByFechaAscHoraInicioAsc(desde, hasta);
        return eventos.stream().map(mapper::toCalendarEventResponse).toList();
    }
}

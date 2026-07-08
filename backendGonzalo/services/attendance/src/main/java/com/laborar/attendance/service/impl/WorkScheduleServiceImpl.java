package com.laborar.attendance.service.impl;

import com.laborar.attendance.dto.CreateWorkScheduleDayRequest;
import com.laborar.attendance.dto.CreateWorkScheduleRequest;
import com.laborar.attendance.dto.UpdateWorkScheduleRequest;
import com.laborar.attendance.dto.UpsertWorkScheduleDayRequest;
import com.laborar.attendance.dto.WorkScheduleDayResponse;
import com.laborar.attendance.dto.WorkScheduleResponse;
import com.laborar.attendance.exception.BusinessException;
import com.laborar.attendance.exception.ResourceNotFoundException;
import com.laborar.attendance.mapper.WorkScheduleMapper;
import com.laborar.attendance.model.WorkSchedule;
import com.laborar.attendance.model.WorkScheduleDay;
import com.laborar.attendance.model.enums.MotivoDia;
import com.laborar.attendance.repository.WorkScheduleDayRepository;
import com.laborar.attendance.repository.WorkScheduleRepository;
import com.laborar.attendance.service.WorkScheduleService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Implementación de los casos de uso del horario mensual.
 * Capa: service (aplicación / negocio).
 */
@Service
public class WorkScheduleServiceImpl implements WorkScheduleService {

    private final WorkScheduleRepository workScheduleRepository;
    private final WorkScheduleDayRepository workScheduleDayRepository;
    private final WorkScheduleMapper workScheduleMapper;

    public WorkScheduleServiceImpl(WorkScheduleRepository workScheduleRepository,
                                   WorkScheduleDayRepository workScheduleDayRepository,
                                   WorkScheduleMapper workScheduleMapper) {
        this.workScheduleRepository = workScheduleRepository;
        this.workScheduleDayRepository = workScheduleDayRepository;
        this.workScheduleMapper = workScheduleMapper;
    }

    @Override
    @Transactional
    public WorkScheduleResponse create(CreateWorkScheduleRequest request) {
        if (workScheduleRepository.existsByEmployeeIdAndAnioAndMes(
                request.employeeId(), request.anio(), request.mes())) {
            throw new BusinessException("Ya existe un horario para ese empleado en %d/%d"
                    .formatted(request.mes(), request.anio()));
        }

        WorkSchedule ws = new WorkSchedule();
        ws.setEmployeeId(request.employeeId());
        ws.setAnio(request.anio());
        ws.setMes(request.mes());
        ws.setZonaHoraria(request.zonaHoraria());
        ws.setToleranciaMin(request.toleranciaMin() != null ? request.toleranciaMin() : 30);

        for (CreateWorkScheduleDayRequest d : request.dias()) {
            WorkScheduleDay day = new WorkScheduleDay();
            day.setWorkSchedule(ws);
            day.setFecha(d.fecha());
            day.setEsLaborable(Boolean.TRUE.equals(d.esLaborable()));
            day.setHoraEntrada(d.horaEntrada());
            day.setHoraSalida(d.horaSalida());
            day.setMotivo(d.motivo() != null ? d.motivo() : MotivoDia.NORMAL);
            ws.getDias().add(day);
        }

        return workScheduleMapper.toResponse(workScheduleRepository.save(ws));
    }

    @Override
    @Transactional(readOnly = true)
    public WorkScheduleResponse getByEmployeeAndMonth(UUID employeeId, int anio, int mes) {
        WorkSchedule ws = workScheduleRepository
                .findByEmployeeIdAndAnioAndMes(employeeId, anio, mes)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Horario", "%s %d/%d".formatted(employeeId, mes, anio)));
        return workScheduleMapper.toResponse(ws);
    }

    @Override
    @Transactional
    public WorkScheduleResponse updateSchedule(UUID scheduleId, UpdateWorkScheduleRequest request) {
        WorkSchedule ws = workScheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Horario", scheduleId));
        if (request.toleranciaMin() != null) ws.setToleranciaMin(request.toleranciaMin());
        if (request.zonaHoraria() != null) ws.setZonaHoraria(request.zonaHoraria());
        return workScheduleMapper.toResponse(workScheduleRepository.save(ws));
    }

    @Override
    @Transactional
    public WorkScheduleDayResponse upsertDay(UUID employeeId, LocalDate fecha,
                                             UpsertWorkScheduleDayRequest request) {
        // El calendario es editable sobre la marcha: se busca el horario del mes de esa fecha.
        WorkSchedule ws = workScheduleRepository
                .findByEmployeeIdAndAnioAndMes(employeeId, fecha.getYear(), fecha.getMonthValue())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Horario", "%s %d/%d (creá el horario del mes primero)"
                                .formatted(employeeId, fecha.getMonthValue(), fecha.getYear())));

        WorkScheduleDay day = workScheduleDayRepository
                .findByWorkScheduleIdAndFecha(ws.getId(), fecha)
                .orElseGet(() -> {
                    WorkScheduleDay nuevo = new WorkScheduleDay();
                    nuevo.setWorkSchedule(ws);
                    nuevo.setFecha(fecha);
                    return nuevo;
                });

        day.setEsLaborable(Boolean.TRUE.equals(request.esLaborable()));
        day.setHoraEntrada(request.horaEntrada());
        day.setHoraSalida(request.horaSalida());
        day.setMotivo(request.motivo() != null ? request.motivo() : MotivoDia.NORMAL);

        return workScheduleMapper.toDayResponse(workScheduleDayRepository.save(day));
    }
}

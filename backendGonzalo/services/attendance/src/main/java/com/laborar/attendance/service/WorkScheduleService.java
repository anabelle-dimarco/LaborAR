package com.laborar.attendance.service;

import com.laborar.attendance.dto.CreateWorkScheduleRequest;
import com.laborar.attendance.dto.UpdateWorkScheduleRequest;
import com.laborar.attendance.dto.UpsertWorkScheduleDayRequest;
import com.laborar.attendance.dto.WorkScheduleDayResponse;
import com.laborar.attendance.dto.WorkScheduleResponse;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Casos de uso del horario mensual (lo carga y edita RRHH).
 * Capa: service (aplicación / negocio).
 */
public interface WorkScheduleService {

    WorkScheduleResponse create(CreateWorkScheduleRequest request);

    WorkScheduleResponse getByEmployeeAndMonth(UUID employeeId, int anio, int mes);

    /** Edita la metadata del horario (tolerancia, zona horaria). */
    WorkScheduleResponse updateSchedule(UUID scheduleId, UpdateWorkScheduleRequest request);

    /** Crea o reemplaza un día puntual del calendario del empleado (editar sobre la marcha). */
    WorkScheduleDayResponse upsertDay(UUID employeeId, LocalDate fecha, UpsertWorkScheduleDayRequest request);
}

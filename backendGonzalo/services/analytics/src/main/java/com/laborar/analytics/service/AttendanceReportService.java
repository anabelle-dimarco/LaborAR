package com.laborar.analytics.service;

import com.laborar.analytics.dto.AreaAttendanceRow;
import com.laborar.analytics.dto.DayAttendanceResponse;
import com.laborar.analytics.dto.EmployeeAttendanceRow;
import com.laborar.analytics.dto.IrregularitiesResponse;
import com.laborar.analytics.dto.OvertimeRow;
import com.laborar.analytics.dto.PunctualityResponse;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Reportes de asistencia (2–8). Capa: service (aplicación / negocio). */
public interface AttendanceReportService {

    DayAttendanceResponse asistenciaDelDia(LocalDate fecha);

    List<EmployeeAttendanceRow> mensualPorEmpleado(int anio, int mes);

    List<AreaAttendanceRow> mensualPorArea(int anio, int mes);

    EmployeeAttendanceRow detalleEmpleado(UUID employeeId, int anio, int mes);

    PunctualityResponse puntualidad(int anio, int mes);

    List<OvertimeRow> horasExtra(int anio, int mes);

    IrregularitiesResponse irregularidades();
}

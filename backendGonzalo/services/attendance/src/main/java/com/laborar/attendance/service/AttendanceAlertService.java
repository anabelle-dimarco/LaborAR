package com.laborar.attendance.service;

import com.laborar.attendance.dto.AttendanceAlertResponse;
import com.laborar.attendance.model.enums.EstadoAlerta;
import com.laborar.attendance.model.enums.TipoAlerta;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Motor y gestión de alertas de irregularidad.
 * Capa: service (aplicación / negocio).
 */
public interface AttendanceAlertService {

    /** Ejecuta las reglas de detección para una fecha. Devuelve cuántas alertas nuevas generó. */
    int generarAlertas(LocalDate fecha);

    List<AttendanceAlertResponse> listar(TipoAlerta tipo, EstadoAlerta estado);

    AttendanceAlertResponse revisar(UUID id);

    AttendanceAlertResponse solicitarJustificacion(UUID id);

    /** Registra la alerta de "marcación manual pendiente" (la invoca la carga manual de RRHH). */
    void registrarMarcacionManualPendiente(UUID employeeId, LocalDate fecha, UUID recordId);
}

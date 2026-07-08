package com.laborar.attendance.service.impl;

import com.laborar.attendance.dto.AttendanceAlertResponse;
import com.laborar.attendance.exception.ResourceNotFoundException;
import com.laborar.attendance.model.AttendanceAlert;
import com.laborar.attendance.model.AttendanceRecord;
import com.laborar.attendance.model.WorkScheduleDay;
import com.laborar.attendance.model.enums.EstadoAlerta;
import com.laborar.attendance.model.enums.TipoAlerta;
import com.laborar.attendance.repository.AttendanceAlertRepository;
import com.laborar.attendance.repository.AttendanceRecordRepository;
import com.laborar.attendance.repository.WorkScheduleDayRepository;
import com.laborar.attendance.service.AttendanceAlertService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Implementación del motor de alertas: 3 reglas de irregularidad + gestión (revisar/justificar).
 * Capa: service (aplicación / negocio).
 */
@Service
public class AttendanceAlertServiceImpl implements AttendanceAlertService {

    private final AttendanceAlertRepository alertRepository;
    private final AttendanceRecordRepository recordRepository;
    private final WorkScheduleDayRepository scheduleDayRepository;

    public AttendanceAlertServiceImpl(AttendanceAlertRepository alertRepository,
                                      AttendanceRecordRepository recordRepository,
                                      WorkScheduleDayRepository scheduleDayRepository) {
        this.alertRepository = alertRepository;
        this.recordRepository = recordRepository;
        this.scheduleDayRepository = scheduleDayRepository;
    }

    @Override
    @Transactional
    public int generarAlertas(LocalDate fecha) {
        int generadas = 0;

        // Regla 1: entrada sin salida registrada.
        for (AttendanceRecord r : recordRepository
                .findByFechaAndHoraEntradaIsNotNullAndHoraSalidaIsNull(fecha)) {
            if (crearSiNoExiste(r.getEmployeeId(), TipoAlerta.ENTRADA_SIN_SALIDA, fecha,
                    "Entrada registrada sin salida", r.getId())) {
                generadas++;
            }
        }

        // Regla 2: ausencia sin permiso (día laborable sin ningún registro).
        for (WorkScheduleDay day : scheduleDayRepository.findByFechaAndEsLaborableTrue(fecha)) {
            UUID employeeId = day.getWorkSchedule().getEmployeeId();
            boolean tieneRegistro = recordRepository
                    .findByEmployeeIdAndFecha(employeeId, fecha).isPresent();
            if (!tieneRegistro && crearSiNoExiste(employeeId, TipoAlerta.AUSENCIA_SIN_PERMISO, fecha,
                    "Día laborable sin marcas ni justificación", null)) {
                generadas++;
            }
        }

        // Regla 3 (MARCACION_MANUAL_PENDIENTE) se genera al momento de la carga manual (ver servicio admin).
        return generadas;
    }

    @Override
    @Transactional
    public void registrarMarcacionManualPendiente(UUID employeeId, LocalDate fecha, UUID recordId) {
        crearSiNoExiste(employeeId, TipoAlerta.MARCACION_MANUAL_PENDIENTE, fecha,
                "Marcación manual cargada por RRHH, pendiente de validación", recordId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceAlertResponse> listar(TipoAlerta tipo, EstadoAlerta estado) {
        List<AttendanceAlert> alertas;
        if (tipo != null && estado != null) {
            alertas = alertRepository.findByTipoAndEstado(tipo, estado);
        } else if (estado != null) {
            alertas = alertRepository.findByEstado(estado);
        } else if (tipo != null) {
            alertas = alertRepository.findByTipo(tipo);
        } else {
            alertas = alertRepository.findAll();
        }
        return alertas.stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public AttendanceAlertResponse revisar(UUID id) {
        AttendanceAlert alert = findAlert(id);
        alert.setEstado(EstadoAlerta.REVISADA);
        return toResponse(alertRepository.save(alert));
    }

    @Override
    @Transactional
    public AttendanceAlertResponse solicitarJustificacion(UUID id) {
        AttendanceAlert alert = findAlert(id);
        // No hay sistema de mails aún; se deja registrado en el detalle y la alerta sigue activa.
        alert.setDetalle((alert.getDetalle() == null ? "" : alert.getDetalle() + " · ")
                + "Justificación solicitada al empleado");
        return toResponse(alertRepository.save(alert));
    }

    // ---------- helpers ----------

    private boolean crearSiNoExiste(UUID employeeId, TipoAlerta tipo, LocalDate fecha,
                                    String detalle, UUID recordId) {
        if (alertRepository.existsByEmployeeIdAndTipoAndFechaAndEstado(
                employeeId, tipo, fecha, EstadoAlerta.ACTIVA)) {
            return false;
        }
        AttendanceAlert alert = new AttendanceAlert();
        alert.setEmployeeId(employeeId);
        alert.setTipo(tipo);
        alert.setFecha(fecha);
        alert.setDetalle(detalle);
        alert.setEstado(EstadoAlerta.ACTIVA);
        alert.setAttendanceRecordId(recordId);
        alertRepository.save(alert);
        return true;
    }

    private AttendanceAlert findAlert(UUID id) {
        return alertRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Alerta", id));
    }

    private AttendanceAlertResponse toResponse(AttendanceAlert a) {
        return new AttendanceAlertResponse(
                a.getId(), a.getEmployeeId(), a.getTipo(), a.getFecha(),
                a.getDetalle(), a.getJustificacion(), a.getEstado(), a.getAttendanceRecordId());
    }
}

package com.laborar.attendance.service.impl;

import com.laborar.attendance.dto.AttendanceRecordResponse;
import com.laborar.attendance.dto.ManualAttendanceRequest;
import com.laborar.attendance.dto.TeamAttendanceResponse;
import com.laborar.attendance.dto.TeamSummaryResponse;
import com.laborar.attendance.mapper.AttendanceMapper;
import com.laborar.attendance.model.AttendanceRecord;
import com.laborar.attendance.model.enums.EstadoAsistencia;
import com.laborar.attendance.model.enums.FuenteMarca;
import com.laborar.attendance.repository.AttendanceRecordRepository;
import com.laborar.attendance.service.AttendanceAdminService;
import com.laborar.attendance.service.AttendanceAlertService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Implementación de las operaciones de supervisión/RRHH.
 * Capa: service (aplicación / negocio).
 */
@Service
public class AttendanceAdminServiceImpl implements AttendanceAdminService {

    private static final Set<EstadoAsistencia> PRESENTES = EnumSet.of(
            EstadoAsistencia.PRESENTE, EstadoAsistencia.TARDE,
            EstadoAsistencia.COMPLETO, EstadoAsistencia.SIN_SALIDA);

    private final AttendanceRecordRepository recordRepository;
    private final AttendanceMapper mapper;
    private final AttendanceAlertService alertService;

    public AttendanceAdminServiceImpl(AttendanceRecordRepository recordRepository,
                                      AttendanceMapper mapper,
                                      AttendanceAlertService alertService) {
        this.recordRepository = recordRepository;
        this.mapper = mapper;
        this.alertService = alertService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeamAttendanceResponse> getTeam(LocalDate fecha, List<UUID> employeeIds) {
        Map<UUID, AttendanceRecord> porEmpleado = recordRepository
                .findByFechaAndEmployeeIdIn(fecha, employeeIds).stream()
                .collect(Collectors.toMap(AttendanceRecord::getEmployeeId, Function.identity()));

        return employeeIds.stream().map(id -> {
            AttendanceRecord r = porEmpleado.get(id);
            if (r == null) {
                return new TeamAttendanceResponse(id, EstadoAsistencia.SIN_MARCAR, null, null, null);
            }
            return new TeamAttendanceResponse(id, r.getEstado(),
                    r.getHoraEntrada(), r.getHoraSalida(), r.getTotalMinutos());
        }).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TeamSummaryResponse getTeamSummary(LocalDate fecha, List<UUID> employeeIds) {
        List<TeamAttendanceResponse> equipo = getTeam(fecha, employeeIds);
        int presentes = 0, ausentes = 0, conPermiso = 0, sinMarcar = 0;
        for (TeamAttendanceResponse t : equipo) {
            if (PRESENTES.contains(t.estado())) presentes++;
            else if (t.estado() == EstadoAsistencia.AUSENTE) ausentes++;
            else if (t.estado() == EstadoAsistencia.AUSENTE_JUST) conPermiso++;
            else sinMarcar++;
        }
        return new TeamSummaryResponse(fecha, equipo.size(), presentes, ausentes, conPermiso, sinMarcar);
    }

    @Override
    @Transactional
    public AttendanceRecordResponse cargarManual(ManualAttendanceRequest req) {
        AttendanceRecord record = recordRepository
                .findByEmployeeIdAndFecha(req.employeeId(), req.fecha())
                .orElseGet(() -> {
                    AttendanceRecord nuevo = new AttendanceRecord();
                    nuevo.setEmployeeId(req.employeeId());
                    nuevo.setFecha(req.fecha());
                    nuevo.setEstado(EstadoAsistencia.SIN_MARCAR);
                    return nuevo;
                });

        if (req.horaEntrada() != null) {
            record.setHoraEntrada(req.horaEntrada());
            record.setFuenteEntrada(FuenteMarca.MANUAL_RRHH);
        }
        if (req.horaSalida() != null) {
            record.setHoraSalida(req.horaSalida());
            record.setFuenteSalida(FuenteMarca.MANUAL_RRHH);
        }
        record.setJustificacion(req.justificacion());
        record.setEstado(resolverEstado(req, record));
        if (record.getHoraEntrada() != null && record.getHoraSalida() != null) {
            record.setTotalMinutos(minutosNetos(record));
        }

        AttendanceRecord guardado = recordRepository.save(record);
        alertService.registrarMarcacionManualPendiente(
                guardado.getEmployeeId(), guardado.getFecha(), guardado.getId());
        return mapper.toResponse(guardado);
    }

    private EstadoAsistencia resolverEstado(ManualAttendanceRequest req, AttendanceRecord record) {
        if (req.estado() != null) {
            return req.estado();
        }
        boolean entrada = record.getHoraEntrada() != null;
        boolean salida = record.getHoraSalida() != null;
        if (entrada && salida) return EstadoAsistencia.COMPLETO;
        if (entrada) return EstadoAsistencia.SIN_SALIDA;
        return EstadoAsistencia.AUSENTE;
    }

    private Integer minutosNetos(AttendanceRecord record) {
        long jornada = Duration.between(record.getHoraEntrada(), record.getHoraSalida()).toMinutes();
        long breaks = record.getBreaks().stream()
                .filter(b -> b.getFin() != null)
                .mapToLong(b -> Duration.between(b.getInicio(), b.getFin()).toMinutes())
                .sum();
        return (int) Math.max(0, jornada - breaks);
    }
}

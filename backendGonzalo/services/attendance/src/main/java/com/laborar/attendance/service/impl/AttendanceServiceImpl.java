package com.laborar.attendance.service.impl;

import com.laborar.attendance.dto.AttendanceRecordResponse;
import com.laborar.attendance.dto.PageResponse;
import com.laborar.attendance.exception.BusinessException;
import com.laborar.attendance.mapper.AttendanceMapper;
import com.laborar.attendance.model.AttendanceBreak;
import com.laborar.attendance.model.AttendanceRecord;
import com.laborar.attendance.model.WorkSchedule;
import com.laborar.attendance.model.WorkScheduleDay;
import com.laborar.attendance.model.enums.EstadoAsistencia;
import com.laborar.attendance.model.enums.FuenteMarca;
import com.laborar.attendance.model.enums.TipoBreak;
import com.laborar.attendance.repository.AttendanceBreakRepository;
import com.laborar.attendance.repository.AttendanceRecordRepository;
import com.laborar.attendance.repository.WorkScheduleDayRepository;
import com.laborar.attendance.repository.WorkScheduleRepository;
import com.laborar.attendance.service.AttendanceService;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Implementación del fichaje. La hora la sella el SERVIDOR (anti-fraude) y se convierte a la zona
 * horaria del empleado (tomada de su WorkSchedule) para decidir Presente/Tarde y calcular horas.
 * Capa: service (aplicación / negocio).
 */
@Service
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceRecordRepository recordRepository;
    private final AttendanceBreakRepository breakRepository;
    private final WorkScheduleRepository scheduleRepository;
    private final WorkScheduleDayRepository scheduleDayRepository;
    private final AttendanceMapper mapper;

    public AttendanceServiceImpl(AttendanceRecordRepository recordRepository,
                                 AttendanceBreakRepository breakRepository,
                                 WorkScheduleRepository scheduleRepository,
                                 WorkScheduleDayRepository scheduleDayRepository,
                                 AttendanceMapper mapper) {
        this.recordRepository = recordRepository;
        this.breakRepository = breakRepository;
        this.scheduleRepository = scheduleRepository;
        this.scheduleDayRepository = scheduleDayRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public AttendanceRecordResponse checkIn(UUID employeeId) {
        Momento m = resolverMomento(employeeId);
        AttendanceRecord record = recordRepository
                .findByEmployeeIdAndFecha(employeeId, m.fecha())
                .orElseGet(() -> nuevoRegistro(employeeId, m.fecha()));

        if (record.getHoraEntrada() != null) {
            throw new BusinessException("Ya registraste tu entrada hoy");
        }
        record.setHoraEntrada(m.hora());
        record.setFuenteEntrada(FuenteMarca.APP);
        record.setCreatedBy(employeeId);
        record.setEstado(estadoEntrada(employeeId, m.fecha(), m.hora()));

        return mapper.toResponse(recordRepository.save(record));
    }

    @Override
    @Transactional
    public AttendanceRecordResponse checkOut(UUID employeeId) {
        Momento m = resolverMomento(employeeId);
        AttendanceRecord record = registroDelDia(employeeId, m.fecha());

        if (record.getHoraEntrada() == null) {
            throw new BusinessException("No registraste tu entrada hoy");
        }
        if (record.getHoraSalida() != null) {
            throw new BusinessException("Ya registraste tu salida hoy");
        }
        if (breakRepository.findByAttendanceRecordIdAndFinIsNull(record.getId()).isPresent()) {
            throw new BusinessException("Tenés un break abierto; cerralo antes de marcar salida");
        }

        record.setHoraSalida(m.hora());
        record.setFuenteSalida(FuenteMarca.APP);
        record.setTotalMinutos(minutosNetos(record));
        record.setEstado(EstadoAsistencia.COMPLETO);

        return mapper.toResponse(recordRepository.save(record));
    }

    @Override
    @Transactional
    public AttendanceRecordResponse startBreak(UUID employeeId, TipoBreak tipo) {
        Momento m = resolverMomento(employeeId);
        AttendanceRecord record = registroDelDia(employeeId, m.fecha());

        if (record.getHoraEntrada() == null) {
            throw new BusinessException("Registrá tu entrada antes de tomar un break");
        }
        if (record.getHoraSalida() != null) {
            throw new BusinessException("La jornada ya está cerrada");
        }
        if (breakRepository.findByAttendanceRecordIdAndFinIsNull(record.getId()).isPresent()) {
            throw new BusinessException("Ya tenés un break abierto");
        }

        AttendanceBreak b = new AttendanceBreak();
        b.setAttendanceRecord(record);
        b.setTipo(tipo != null ? tipo : TipoBreak.ALMUERZO);
        b.setInicio(m.hora());
        record.getBreaks().add(b);

        return mapper.toResponse(recordRepository.save(record));
    }

    @Override
    @Transactional
    public AttendanceRecordResponse endBreak(UUID employeeId) {
        Momento m = resolverMomento(employeeId);
        AttendanceRecord record = registroDelDia(employeeId, m.fecha());

        AttendanceBreak abierto = breakRepository
                .findByAttendanceRecordIdAndFinIsNull(record.getId())
                .orElseThrow(() -> new BusinessException("No tenés un break abierto"));
        abierto.setFin(m.hora());
        breakRepository.save(abierto);

        return mapper.toResponse(record);
    }

    @Override
    @Transactional(readOnly = true)
    public AttendanceRecordResponse getToday(UUID employeeId) {
        Momento m = resolverMomento(employeeId);
        return recordRepository.findByEmployeeIdAndFecha(employeeId, m.fecha())
                .map(mapper::toResponse)
                .orElseGet(() -> new AttendanceRecordResponse(
                        null, employeeId, m.fecha(), null, null, null, null, null,
                        EstadoAsistencia.SIN_MARCAR, null, null, List.of()));
    }

    @Override
    @Transactional(readOnly = true)
    public java.util.List<AttendanceRecordResponse> getRecords(LocalDate desde, LocalDate hasta, UUID employeeId) {
        java.util.List<com.laborar.attendance.model.AttendanceRecord> records = employeeId != null
                ? recordRepository.findByEmployeeIdAndFechaBetween(employeeId, desde, hasta)
                : recordRepository.findByFechaBetween(desde, hasta);
        return records.stream().map(mapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AttendanceRecordResponse> getHistory(
            UUID employeeId, LocalDate desde, LocalDate hasta, Pageable pageable) {
        LocalDate hoy = LocalDate.now(ZoneOffset.UTC);
        LocalDate d = desde != null ? desde : hoy.minusDays(30);
        LocalDate h = hasta != null ? hasta : hoy;
        return PageResponse.from(
                recordRepository.findByEmployeeIdAndFechaBetween(employeeId, d, h, pageable)
                        .map(mapper::toResponse));
    }

    // ---------- helpers ----------

    /** Zona horaria por defecto del dominio (Argentina) cuando el empleado no tiene horario cargado. */
    private static final ZoneId ZONA_DEFECTO = ZoneId.of("America/Argentina/Buenos_Aires");

    /** Momento actual del empleado: fecha y hora locales según su zona horaria. */
    private Momento resolverMomento(UUID employeeId) {
        Instant now = Instant.now();
        ZonedDateTime utc = now.atZone(ZoneOffset.UTC);
        WorkSchedule sched = scheduleRepository
                .findByEmployeeIdAndAnioAndMes(employeeId, utc.getYear(), utc.getMonthValue())
                .orElse(null);
        ZoneId zone = sched != null ? ZoneId.of(sched.getZonaHoraria()) : ZONA_DEFECTO;
        ZonedDateTime local = now.atZone(zone);
        return new Momento(local.toLocalDate(), local.toLocalTime().withNano(0));
    }

    private AttendanceRecord nuevoRegistro(UUID employeeId, LocalDate fecha) {
        AttendanceRecord r = new AttendanceRecord();
        r.setEmployeeId(employeeId);
        r.setFecha(fecha);
        r.setEstado(EstadoAsistencia.SIN_MARCAR);
        return r;
    }

    private AttendanceRecord registroDelDia(UUID employeeId, LocalDate fecha) {
        return recordRepository.findByEmployeeIdAndFecha(employeeId, fecha)
                .orElseThrow(() -> new BusinessException("No registraste tu entrada hoy"));
    }

    /** Presente/Tarde según la hora pactada del día + tolerancia. Sin horario definido → Presente. */
    private EstadoAsistencia estadoEntrada(UUID employeeId, LocalDate fecha, LocalTime hora) {
        WorkSchedule sched = scheduleRepository
                .findByEmployeeIdAndAnioAndMes(employeeId, fecha.getYear(), fecha.getMonthValue())
                .orElse(null);
        if (sched == null) {
            return EstadoAsistencia.PRESENTE;
        }
        WorkScheduleDay day = scheduleDayRepository
                .findByWorkScheduleIdAndFecha(sched.getId(), fecha)
                .orElse(null);
        if (day == null || !day.isEsLaborable() || day.getHoraEntrada() == null) {
            return EstadoAsistencia.PRESENTE;
        }
        LocalTime limite = day.getHoraEntrada().plusMinutes(sched.getToleranciaMin());
        return hora.isAfter(limite) ? EstadoAsistencia.TARDE : EstadoAsistencia.PRESENTE;
    }

    /** Minutos netos = (salida - entrada) - suma de breaks cerrados. */
    private Integer minutosNetos(AttendanceRecord record) {
        long jornada = Duration.between(record.getHoraEntrada(), record.getHoraSalida()).toMinutes();
        long breaks = record.getBreaks().stream()
                .filter(b -> b.getFin() != null)
                .mapToLong(b -> Duration.between(b.getInicio(), b.getFin()).toMinutes())
                .sum();
        return (int) Math.max(0, jornada - breaks);
    }

    /** Fecha y hora locales del empleado en este instante. */
    private record Momento(LocalDate fecha, LocalTime hora) {
    }
}

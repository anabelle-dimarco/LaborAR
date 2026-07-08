package com.laborar.analytics.service.impl;

import com.laborar.analytics.client.AttendanceClient;
import com.laborar.analytics.client.EmployeesClient;
import com.laborar.analytics.client.dto.ExtAlert;
import com.laborar.analytics.client.dto.ExtAttendanceRecord;
import com.laborar.analytics.client.dto.ExtEmployee;
import com.laborar.analytics.dto.AreaAttendanceRow;
import com.laborar.analytics.dto.DayAttendanceResponse;
import com.laborar.analytics.dto.EmployeeAttendanceRow;
import com.laborar.analytics.dto.IrregularitiesResponse;
import com.laborar.analytics.dto.OvertimeRow;
import com.laborar.analytics.dto.PunctualityResponse;
import com.laborar.analytics.service.AttendanceReportService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Implementación de los reportes de asistencia. Agrega registros traídos de MS-2 cruzados con
 * empleados de MS-1. Capa: service (aplicación / negocio).
 */
@Service
public class AttendanceReportServiceImpl implements AttendanceReportService {

    private static final Set<String> PRESENTES = Set.of("PRESENTE", "TARDE", "COMPLETO", "SIN_SALIDA");

    private final EmployeesClient employeesClient;
    private final AttendanceClient attendanceClient;

    public AttendanceReportServiceImpl(EmployeesClient employeesClient, AttendanceClient attendanceClient) {
        this.employeesClient = employeesClient;
        this.attendanceClient = attendanceClient;
    }

    @Override
    public DayAttendanceResponse asistenciaDelDia(LocalDate fecha) {
        int total = employeesClient.all().size();
        List<ExtAttendanceRecord> recs = attendanceClient.records(fecha, fecha, null);
        int presentes = (int) recs.stream().filter(r -> PRESENTES.contains(r.estado())).count();
        int tarde = (int) recs.stream().filter(r -> "TARDE".equals(r.estado())).count();
        int ausentes = (int) recs.stream().filter(r -> "AUSENTE".equals(r.estado())).count();
        int conPermiso = (int) recs.stream().filter(r -> "AUSENTE_JUST".equals(r.estado())).count();
        int conRegistro = presentes + ausentes + conPermiso;
        int sinMarcar = Math.max(0, total - conRegistro);
        return new DayAttendanceResponse(fecha, total, presentes, ausentes, tarde, conPermiso, sinMarcar);
    }

    @Override
    public List<EmployeeAttendanceRow> mensualPorEmpleado(int anio, int mes) {
        LocalDate desde = LocalDate.of(anio, mes, 1);
        LocalDate hasta = desde.withDayOfMonth(desde.lengthOfMonth());
        Map<UUID, ExtEmployee> empleados = empleadosPorId();
        Map<UUID, List<ExtAttendanceRecord>> porEmpleado = attendanceClient.records(desde, hasta, null)
                .stream().collect(Collectors.groupingBy(ExtAttendanceRecord::employeeId));

        return porEmpleado.entrySet().stream()
                .map(e -> fila(empleados.get(e.getKey()), e.getKey(), e.getValue()))
                .toList();
    }

    @Override
    public List<AreaAttendanceRow> mensualPorArea(int anio, int mes) {
        Map<UUID, ExtEmployee> empleados = empleadosPorId();
        // Agrupo las filas por empleado sumándolas por área.
        Map<UUID, List<EmployeeAttendanceRow>> porArea = mensualPorEmpleado(anio, mes).stream()
                .collect(Collectors.groupingBy(row -> {
                    ExtEmployee emp = empleados.get(row.employeeId());
                    return emp != null && emp.areaId() != null ? emp.areaId() : new UUID(0, 0);
                }));

        return porArea.entrySet().stream().map(e -> {
            List<EmployeeAttendanceRow> filas = e.getValue();
            String areaNombre = filas.stream()
                    .map(EmployeeAttendanceRow::areaNombre).filter(n -> n != null).findFirst().orElse("Sin área");
            long presentes = filas.stream().mapToLong(EmployeeAttendanceRow::diasPresentes).sum();
            long ausentes = filas.stream().mapToLong(EmployeeAttendanceRow::diasAusentes).sum();
            double horas = filas.stream().mapToDouble(EmployeeAttendanceRow::horasNetas).sum();
            return new AreaAttendanceRow(e.getKey(), areaNombre, filas.size(), presentes, ausentes, round(horas));
        }).toList();
    }

    @Override
    public EmployeeAttendanceRow detalleEmpleado(UUID employeeId, int anio, int mes) {
        LocalDate desde = LocalDate.of(anio, mes, 1);
        LocalDate hasta = desde.withDayOfMonth(desde.lengthOfMonth());
        List<ExtAttendanceRecord> recs = attendanceClient.records(desde, hasta, employeeId);
        return fila(empleadosPorId().get(employeeId), employeeId, recs);
    }

    @Override
    public PunctualityResponse puntualidad(int anio, int mes) {
        LocalDate desde = LocalDate.of(anio, mes, 1);
        LocalDate hasta = desde.withDayOfMonth(desde.lengthOfMonth());
        Map<UUID, ExtEmployee> empleados = empleadosPorId();
        List<ExtAttendanceRecord> recs = attendanceClient.records(desde, hasta, null);

        double general = puntualidadDe(recs);

        Map<String, Double> porArea = recs.stream()
                .filter(r -> empleados.containsKey(r.employeeId()))
                .collect(Collectors.groupingBy(
                        r -> nombreArea(empleados.get(r.employeeId())),
                        LinkedHashMap::new,
                        Collectors.collectingAndThen(Collectors.toList(), this::puntualidadDe)));

        return new PunctualityResponse(general, porArea);
    }

    @Override
    public List<OvertimeRow> horasExtra(int anio, int mes) {
        LocalDate desde = LocalDate.of(anio, mes, 1);
        LocalDate hasta = desde.withDayOfMonth(desde.lengthOfMonth());
        double semanas = (ChronoUnit.DAYS.between(desde, hasta) + 1) / 7.0;
        Map<UUID, ExtEmployee> empleados = empleadosPorId();

        Map<UUID, List<ExtAttendanceRecord>> porEmpleado = attendanceClient.records(desde, hasta, null)
                .stream().collect(Collectors.groupingBy(ExtAttendanceRecord::employeeId));

        return porEmpleado.entrySet().stream().map(e -> {
            ExtEmployee emp = empleados.get(e.getKey());
            double trabajadas = e.getValue().stream()
                    .mapToInt(r -> r.totalMinutos() != null ? r.totalMinutos() : 0).sum() / 60.0;
            double objetivo = emp != null && emp.horasSemanales() != null ? emp.horasSemanales() * semanas : 0;
            double extra = Math.max(0, trabajadas - objetivo);
            return new OvertimeRow(e.getKey(), emp != null ? emp.nombreCompleto() : null,
                    round(trabajadas), round(objetivo), round(extra));
        }).toList();
    }

    @Override
    public IrregularitiesResponse irregularidades() {
        List<ExtAlert> alertas = attendanceClient.alerts(null, null);
        Map<String, Long> porTipo = alertas.stream()
                .collect(Collectors.groupingBy(ExtAlert::tipo, Collectors.counting()));
        Map<String, Long> porEstado = alertas.stream()
                .collect(Collectors.groupingBy(ExtAlert::estado, Collectors.counting()));
        return new IrregularitiesResponse(alertas.size(), porTipo, porEstado);
    }

    // ---------- helpers ----------

    private Map<UUID, ExtEmployee> empleadosPorId() {
        return employeesClient.all().stream().collect(Collectors.toMap(ExtEmployee::id, Function.identity()));
    }

    private EmployeeAttendanceRow fila(ExtEmployee emp, UUID employeeId, List<ExtAttendanceRecord> recs) {
        long presentes = recs.stream().filter(r -> PRESENTES.contains(r.estado())).count();
        long tarde = recs.stream().filter(r -> "TARDE".equals(r.estado())).count();
        long ausentes = recs.stream().filter(r -> "AUSENTE".equals(r.estado())).count();
        long conPermiso = recs.stream().filter(r -> "AUSENTE_JUST".equals(r.estado())).count();
        long inconsistencias = recs.stream().filter(r -> "SIN_SALIDA".equals(r.estado())).count();
        double horas = recs.stream().mapToInt(r -> r.totalMinutos() != null ? r.totalMinutos() : 0).sum() / 60.0;
        double promedio = presentes > 0 ? horas / presentes : 0;
        return new EmployeeAttendanceRow(
                employeeId,
                emp != null ? emp.nombreCompleto() : null,
                emp != null ? emp.areaNombre() : null,
                presentes, tarde, ausentes, conPermiso, round(horas), round(promedio), inconsistencias);
    }

    private double puntualidadDe(List<ExtAttendanceRecord> recs) {
        long conEntrada = recs.stream().filter(r -> PRESENTES.contains(r.estado())).count();
        long tarde = recs.stream().filter(r -> "TARDE".equals(r.estado())).count();
        return conEntrada == 0 ? 0 : round((conEntrada - tarde) * 100.0 / conEntrada);
    }

    private String nombreArea(ExtEmployee emp) {
        return emp != null && emp.areaNombre() != null ? emp.areaNombre() : "Sin área";
    }

    private double round(double v) {
        return Math.round(v * 10.0) / 10.0;
    }
}

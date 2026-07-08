package com.laborar.analytics.service.impl;

import com.laborar.analytics.client.AttendanceClient;
import com.laborar.analytics.client.EmployeesClient;
import com.laborar.analytics.client.OkrsClient;
import com.laborar.analytics.client.PermissionsClient;
import com.laborar.analytics.client.dto.ExtAttendanceRecord;
import com.laborar.analytics.client.dto.ExtEmployee;
import com.laborar.analytics.client.dto.ExtObjective;
import com.laborar.analytics.dto.AreaProductivityRow;
import com.laborar.analytics.dto.ProductivityOverviewResponse;
import com.laborar.analytics.service.ProductivityReportService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Implementación de los reportes de productividad. Cruza empleados (MS-1), asistencia del mes (MS-2)
 * y OKRs (MS-4) por área. Capa: service (aplicación / negocio).
 */
@Service
public class ProductivityReportServiceImpl implements ProductivityReportService {

    private static final Set<String> PRESENTES = Set.of("PRESENTE", "TARDE", "COMPLETO", "SIN_SALIDA");

    private final EmployeesClient employeesClient;
    private final AttendanceClient attendanceClient;
    private final OkrsClient okrsClient;
    private final PermissionsClient permissionsClient;

    public ProductivityReportServiceImpl(EmployeesClient employeesClient, AttendanceClient attendanceClient,
                                         OkrsClient okrsClient, PermissionsClient permissionsClient) {
        this.employeesClient = employeesClient;
        this.attendanceClient = attendanceClient;
        this.okrsClient = okrsClient;
        this.permissionsClient = permissionsClient;
    }

    @Override
    public List<AreaProductivityRow> porArea() {
        LocalDate hoy = LocalDate.now(ZoneOffset.UTC);
        LocalDate desde = hoy.withDayOfMonth(1);
        LocalDate hasta = desde.withDayOfMonth(desde.lengthOfMonth());

        List<ExtAttendanceRecord> records = attendanceClient.records(desde, hasta, null);
        List<ExtObjective> objetivos = okrsClient.objectives(null);

        Map<UUID, List<ExtEmployee>> porArea = employeesClient.all().stream()
                .filter(e -> e.areaId() != null)
                .collect(Collectors.groupingBy(ExtEmployee::areaId));

        return porArea.entrySet().stream().map(entry -> {
            List<ExtEmployee> emps = entry.getValue();
            Set<UUID> ids = emps.stream().map(ExtEmployee::id).collect(Collectors.toSet());
            String nombre = emps.get(0).areaNombre();

            List<ExtAttendanceRecord> recs = records.stream()
                    .filter(r -> ids.contains(r.employeeId())).toList();
            double puntualidad = puntualidadDe(recs);
            long presentes = recs.stream().filter(r -> PRESENTES.contains(r.estado())).count();
            long ausentes = recs.stream().filter(r -> "AUSENTE".equals(r.estado())).count();
            double asistencia = presentes + ausentes == 0 ? 0 : round(presentes * 100.0 / (presentes + ausentes));
            double cumplimiento = round(objetivos.stream()
                    .filter(o -> ids.contains(o.ownerId()))
                    .mapToInt(ExtObjective::progreso).average().orElse(0));
            double score = (puntualidad + asistencia + cumplimiento) / 3.0;
            String estado = score >= 90 ? "Óptimo" : score >= 75 ? "Estable" : "Atención";

            return new AreaProductivityRow(entry.getKey(), nombre, emps.size(),
                    puntualidad, asistencia, cumplimiento, estado);
        }).toList();
    }

    @Override
    public ProductivityOverviewResponse overview() {
        LocalDate hoy = LocalDate.now(ZoneOffset.UTC);
        LocalDate desde = hoy.withDayOfMonth(1);
        LocalDate hasta = desde.withDayOfMonth(desde.lengthOfMonth());

        double puntualidad = puntualidadDe(attendanceClient.records(desde, hasta, null));
        long permisos = permissionsClient.all().size();
        double cumplimiento = round(okrsClient.objectives(null).stream()
                .mapToInt(ExtObjective::progreso).average().orElse(0));
        return new ProductivityOverviewResponse(puntualidad, permisos, cumplimiento);
    }

    private double puntualidadDe(List<ExtAttendanceRecord> recs) {
        long conEntrada = recs.stream().filter(r -> PRESENTES.contains(r.estado())).count();
        long tarde = recs.stream().filter(r -> "TARDE".equals(r.estado())).count();
        return conEntrada == 0 ? 0 : round((conEntrada - tarde) * 100.0 / conEntrada);
    }

    private double round(double v) {
        return Math.round(v * 10.0) / 10.0;
    }
}

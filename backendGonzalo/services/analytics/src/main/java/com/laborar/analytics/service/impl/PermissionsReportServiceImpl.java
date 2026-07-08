package com.laborar.analytics.service.impl;

import com.laborar.analytics.client.PermissionsClient;
import com.laborar.analytics.client.dto.ExtPermission;
import com.laborar.analytics.dto.PermissionsReportResponse;
import com.laborar.analytics.dto.RecoveryReportResponse;
import com.laborar.analytics.dto.TypeDistributionRow;
import com.laborar.analytics.service.PermissionsReportService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Implementación de los reportes de permisos. Capa: service (aplicación / negocio). */
@Service
public class PermissionsReportServiceImpl implements PermissionsReportService {

    private final PermissionsClient permissionsClient;

    public PermissionsReportServiceImpl(PermissionsClient permissionsClient) {
        this.permissionsClient = permissionsClient;
    }

    @Override
    public PermissionsReportResponse resumen() {
        List<ExtPermission> ps = permissionsClient.all();
        long pendientes = ps.stream().filter(p -> "PENDIENTE".equals(p.estado())).count();
        long aprobados = ps.stream().filter(p -> "APROBADO".equals(p.estado())).count();
        long rechazados = ps.stream().filter(p -> "RECHAZADO".equals(p.estado())).count();
        long aRecuperar = ps.stream().mapToLong(p -> p.horasARecuperar() != null ? p.horasARecuperar() : 0).sum();
        long recuperadas = ps.stream().mapToLong(p -> p.horasRecuperadas() != null ? p.horasRecuperadas() : 0).sum();
        return new PermissionsReportResponse(ps.size(), pendientes, aprobados, rechazados, aRecuperar, recuperadas);
    }

    @Override
    public List<TypeDistributionRow> distribucionPorTipo() {
        List<ExtPermission> ps = permissionsClient.all();
        long total = ps.size();
        Map<String, Long> porTipo = ps.stream()
                .collect(Collectors.groupingBy(p -> p.tipoNombre() != null ? p.tipoNombre() : "Sin tipo",
                        Collectors.counting()));
        return porTipo.entrySet().stream()
                .map(e -> new TypeDistributionRow(e.getKey(), e.getValue(),
                        total == 0 ? 0 : Math.round(e.getValue() * 1000.0 / total) / 10.0))
                .toList();
    }

    @Override
    public RecoveryReportResponse recuperacion() {
        List<ExtPermission> recuperables = permissionsClient.all().stream()
                .filter(p -> p.horasARecuperar() != null && p.horasARecuperar() > 0)
                .toList();
        long aRecuperar = recuperables.stream().mapToLong(ExtPermission::horasARecuperar).sum();
        long recuperadas = recuperables.stream()
                .mapToLong(p -> p.horasRecuperadas() != null ? p.horasRecuperadas() : 0).sum();
        long completos = recuperables.stream()
                .filter(p -> nz(p.horasRecuperadas()) >= p.horasARecuperar()).count();
        long enProceso = recuperables.stream()
                .filter(p -> nz(p.horasRecuperadas()) > 0 && nz(p.horasRecuperadas()) < p.horasARecuperar()).count();
        long sinRecuperar = recuperables.stream().filter(p -> nz(p.horasRecuperadas()) == 0).count();
        double pct = aRecuperar == 0 ? 0 : Math.round(recuperadas * 1000.0 / aRecuperar) / 10.0;
        return new RecoveryReportResponse(recuperables.size(), aRecuperar, recuperadas, pct,
                completos, enProceso, sinRecuperar);
    }

    private int nz(Integer v) {
        return v != null ? v : 0;
    }
}

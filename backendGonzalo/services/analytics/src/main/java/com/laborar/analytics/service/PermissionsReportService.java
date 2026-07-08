package com.laborar.analytics.service;

import com.laborar.analytics.dto.PermissionsReportResponse;
import com.laborar.analytics.dto.RecoveryReportResponse;
import com.laborar.analytics.dto.TypeDistributionRow;

import java.util.List;

/** Reportes de permisos (9–11). Capa: service (aplicación / negocio). */
public interface PermissionsReportService {

    PermissionsReportResponse resumen();

    List<TypeDistributionRow> distribucionPorTipo();

    RecoveryReportResponse recuperacion();
}

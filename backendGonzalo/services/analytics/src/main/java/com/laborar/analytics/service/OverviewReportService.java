package com.laborar.analytics.service;

import com.laborar.analytics.dto.DashboardResponse;
import com.laborar.analytics.dto.HeadcountResponse;

/** Reportes generales: dashboard (1) y headcount (17). Capa: service (aplicación / negocio). */
public interface OverviewReportService {

    DashboardResponse dashboard();

    HeadcountResponse headcount();
}

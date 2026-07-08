package com.laborar.analytics.service;

import com.laborar.analytics.dto.AreaProductivityRow;
import com.laborar.analytics.dto.ProductivityOverviewResponse;

import java.util.List;

/** Reportes de productividad (15–16). Capa: service (aplicación / negocio). */
public interface ProductivityReportService {

    List<AreaProductivityRow> porArea();

    ProductivityOverviewResponse overview();
}

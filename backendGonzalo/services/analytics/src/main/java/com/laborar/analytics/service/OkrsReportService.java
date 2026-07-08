package com.laborar.analytics.service;

import com.laborar.analytics.dto.OkrsSummaryResponse;
import com.laborar.analytics.dto.OwnerOkrsRow;
import com.laborar.analytics.dto.TaskSummaryResponse;

import java.util.List;

/** Reportes de OKRs y tareas (12–14). Capa: service (aplicación / negocio). */
public interface OkrsReportService {

    OkrsSummaryResponse consolidado();

    List<OwnerOkrsRow> porOwner();

    TaskSummaryResponse resumenTareas();
}

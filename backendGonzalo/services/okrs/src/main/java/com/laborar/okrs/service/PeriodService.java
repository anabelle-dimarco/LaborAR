package com.laborar.okrs.service;

import com.laborar.okrs.dto.CreatePeriodRequest;
import com.laborar.okrs.dto.PeriodResponse;

import java.util.List;

/** Casos de uso de períodos. Capa: service (aplicación / negocio). */
public interface PeriodService {
    PeriodResponse crear(CreatePeriodRequest request);

    List<PeriodResponse> listarActivos();
}

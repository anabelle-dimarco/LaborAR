package com.laborar.okrs.service;

import com.laborar.okrs.dto.CheckInItemResponse;
import com.laborar.okrs.dto.CheckInResponse;
import com.laborar.okrs.dto.CreateCheckInRequest;
import com.laborar.okrs.dto.PageResponse;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

/** Casos de uso de check-ins. Capa: service (aplicación / negocio). */
public interface CheckInService {

    CheckInResponse crear(UUID autorId, CreateCheckInRequest request);

    CheckInResponse getById(UUID id);

    PageResponse<CheckInResponse> listarPorAutor(UUID autorId, Pageable pageable);

    /** Historial de avances de un objetivo (tendencia). */
    List<CheckInItemResponse> historialObjetivo(UUID objectiveId);
}

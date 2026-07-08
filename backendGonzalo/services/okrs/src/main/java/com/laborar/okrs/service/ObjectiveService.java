package com.laborar.okrs.service;

import com.laborar.okrs.dto.CreateKeyResultRequest;
import com.laborar.okrs.dto.CreateObjectiveRequest;
import com.laborar.okrs.dto.KeyResultResponse;
import com.laborar.okrs.dto.ObjectiveResponse;
import com.laborar.okrs.dto.PageResponse;
import com.laborar.okrs.dto.UpdateObjectiveRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

/** Casos de uso de objetivos y key results. Capa: service (aplicación / negocio). */
public interface ObjectiveService {

    ObjectiveResponse crear(CreateObjectiveRequest request);

    PageResponse<ObjectiveResponse> listar(UUID periodId, UUID ownerId, Pageable pageable);

    ObjectiveResponse getById(UUID id);

    ObjectiveResponse actualizar(UUID id, UpdateObjectiveRequest request);

    KeyResultResponse agregarKeyResult(UUID objectiveId, CreateKeyResultRequest request);

    List<KeyResultResponse> listarKeyResults(UUID objectiveId);
}

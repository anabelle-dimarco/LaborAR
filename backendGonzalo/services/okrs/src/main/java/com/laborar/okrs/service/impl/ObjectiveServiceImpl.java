package com.laborar.okrs.service.impl;

import com.laborar.okrs.client.EmployeeClient;
import com.laborar.okrs.dto.CreateKeyResultRequest;
import com.laborar.okrs.dto.CreateObjectiveRequest;
import com.laborar.okrs.dto.KeyResultResponse;
import com.laborar.okrs.dto.ObjectiveResponse;
import com.laborar.okrs.dto.PageResponse;
import com.laborar.okrs.dto.UpdateObjectiveRequest;
import com.laborar.okrs.exception.ResourceNotFoundException;
import com.laborar.okrs.mapper.OkrsMapper;
import com.laborar.okrs.model.KeyResult;
import com.laborar.okrs.model.Objective;
import com.laborar.okrs.model.Period;
import com.laborar.okrs.model.enums.EstadoSalud;
import com.laborar.okrs.repository.KeyResultRepository;
import com.laborar.okrs.repository.ObjectiveRepository;
import com.laborar.okrs.repository.PeriodRepository;
import com.laborar.okrs.repository.spec.ObjectiveSpecifications;
import com.laborar.okrs.service.ObjectiveService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/** Implementación de objetivos y key results. Capa: service (aplicación / negocio). */
@Service
public class ObjectiveServiceImpl implements ObjectiveService {

    private final ObjectiveRepository objectiveRepository;
    private final PeriodRepository periodRepository;
    private final KeyResultRepository keyResultRepository;
    private final OkrsMapper mapper;
    private final EmployeeClient employeeClient;

    public ObjectiveServiceImpl(ObjectiveRepository objectiveRepository,
                                PeriodRepository periodRepository,
                                KeyResultRepository keyResultRepository,
                                OkrsMapper mapper,
                                EmployeeClient employeeClient) {
        this.objectiveRepository = objectiveRepository;
        this.periodRepository = periodRepository;
        this.keyResultRepository = keyResultRepository;
        this.mapper = mapper;
        this.employeeClient = employeeClient;
    }

    @Override
    @Transactional
    public ObjectiveResponse crear(CreateObjectiveRequest req) {
        if (!employeeClient.existe(req.ownerId())) {
            throw new ResourceNotFoundException("Empleado (owner)", req.ownerId());
        }
        Period period = periodRepository.findById(req.periodId())
                .orElseThrow(() -> new ResourceNotFoundException("Período", req.periodId()));

        Objective o = new Objective();
        o.setTitulo(req.titulo());
        o.setDescripcion(req.descripcion());
        o.setOwnerId(req.ownerId());
        o.setPeriod(period);
        o.setProgreso(0);
        o.setEstadoSalud(EstadoSalud.fromProgreso(0));
        return mapper.toObjectiveResponse(objectiveRepository.save(o));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ObjectiveResponse> listar(UUID periodId, UUID ownerId, Pageable pageable) {
        Specification<Objective> spec = Specification
                .where(ObjectiveSpecifications.periodId(periodId))
                .and(ObjectiveSpecifications.ownerId(ownerId));
        return PageResponse.from(objectiveRepository.findAll(spec, pageable).map(mapper::toObjectiveResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public ObjectiveResponse getById(UUID id) {
        return mapper.toObjectiveResponse(findObjective(id));
    }

    @Override
    @Transactional
    public ObjectiveResponse actualizar(UUID id, UpdateObjectiveRequest req) {
        Objective o = findObjective(id);
        if (req.titulo() != null) o.setTitulo(req.titulo());
        if (req.descripcion() != null) o.setDescripcion(req.descripcion());
        if (req.ownerId() != null) {
            if (!employeeClient.existe(req.ownerId())) {
                throw new ResourceNotFoundException("Empleado (owner)", req.ownerId());
            }
            o.setOwnerId(req.ownerId());
        }
        return mapper.toObjectiveResponse(objectiveRepository.save(o));
    }

    @Override
    @Transactional
    public KeyResultResponse agregarKeyResult(UUID objectiveId, CreateKeyResultRequest req) {
        Objective o = findObjective(objectiveId);
        KeyResult kr = new KeyResult();
        kr.setObjective(o);
        kr.setTitulo(req.titulo());
        kr.setDescripcion(req.descripcion());
        kr.setProgreso(req.progreso());
        return mapper.toKeyResultResponse(keyResultRepository.save(kr));
    }

    @Override
    @Transactional(readOnly = true)
    public List<KeyResultResponse> listarKeyResults(UUID objectiveId) {
        findObjective(objectiveId);
        return keyResultRepository.findByObjectiveId(objectiveId).stream()
                .map(mapper::toKeyResultResponse)
                .toList();
    }

    private Objective findObjective(UUID id) {
        return objectiveRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Objetivo", id));
    }
}

package com.laborar.okrs.service.impl;

import com.laborar.okrs.client.EmployeeClient;
import com.laborar.okrs.dto.CheckInItemRequest;
import com.laborar.okrs.dto.CheckInItemResponse;
import com.laborar.okrs.dto.CheckInResponse;
import com.laborar.okrs.dto.CreateCheckInRequest;
import com.laborar.okrs.dto.PageResponse;
import com.laborar.okrs.exception.ResourceNotFoundException;
import com.laborar.okrs.mapper.OkrsMapper;
import com.laborar.okrs.model.CheckIn;
import com.laborar.okrs.model.CheckInItem;
import com.laborar.okrs.model.Objective;
import com.laborar.okrs.model.enums.EstadoCheckIn;
import com.laborar.okrs.model.enums.EstadoSalud;
import com.laborar.okrs.repository.CheckInItemRepository;
import com.laborar.okrs.repository.CheckInRepository;
import com.laborar.okrs.repository.ObjectiveRepository;
import com.laborar.okrs.service.CheckInService;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

/**
 * Implementación de check-ins. Si el check-in se ENVÍA, aplica el progreso reportado a cada objetivo
 * y recalcula su salud. En BORRADOR solo se guarda. Capa: service (aplicación / negocio).
 */
@Service
public class CheckInServiceImpl implements CheckInService {

    private final CheckInRepository checkInRepository;
    private final CheckInItemRepository checkInItemRepository;
    private final ObjectiveRepository objectiveRepository;
    private final OkrsMapper mapper;
    private final EmployeeClient employeeClient;

    public CheckInServiceImpl(CheckInRepository checkInRepository,
                              CheckInItemRepository checkInItemRepository,
                              ObjectiveRepository objectiveRepository,
                              OkrsMapper mapper,
                              EmployeeClient employeeClient) {
        this.checkInRepository = checkInRepository;
        this.checkInItemRepository = checkInItemRepository;
        this.objectiveRepository = objectiveRepository;
        this.mapper = mapper;
        this.employeeClient = employeeClient;
    }

    @Override
    @Transactional
    public CheckInResponse crear(UUID autorId, CreateCheckInRequest req) {
        if (!employeeClient.existe(autorId)) {
            throw new ResourceNotFoundException("Empleado (autor)", autorId);
        }

        CheckIn c = new CheckIn();
        c.setAutorId(autorId);
        c.setFecha(req.fecha() != null ? req.fecha() : LocalDate.now(ZoneOffset.UTC));
        c.setVictorias(req.victorias());
        c.setImpedimentos(req.impedimentos());
        c.setComentariosGerencia(req.comentariosGerencia());
        c.setSolicitaApoyo(req.solicitaApoyo());
        c.setEstado(req.estado() != null ? req.estado() : EstadoCheckIn.BORRADOR);

        boolean enviado = c.getEstado() == EstadoCheckIn.ENVIADO;

        if (req.items() != null) {
            for (CheckInItemRequest itemReq : req.items()) {
                Objective obj = objectiveRepository.findById(itemReq.objectiveId())
                        .orElseThrow(() -> new ResourceNotFoundException("Objetivo", itemReq.objectiveId()));

                CheckInItem item = new CheckInItem();
                item.setCheckIn(c);
                item.setObjective(obj);
                item.setProgreso(itemReq.progreso());
                c.getItems().add(item);

                if (enviado) {
                    obj.setProgreso(itemReq.progreso());
                    obj.setEstadoSalud(EstadoSalud.fromProgreso(itemReq.progreso()));
                    obj.setUltimaActualizacion(OffsetDateTime.now());
                    objectiveRepository.save(obj);
                }
            }
        }

        return mapper.toCheckInResponse(checkInRepository.save(c));
    }

    @Override
    @Transactional(readOnly = true)
    public CheckInResponse getById(UUID id) {
        return mapper.toCheckInResponse(checkInRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Check-in", id)));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<CheckInResponse> listarPorAutor(UUID autorId, Pageable pageable) {
        return PageResponse.from(checkInRepository
                .findByAutorIdOrderByFechaDesc(autorId, pageable)
                .map(mapper::toCheckInResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CheckInItemResponse> historialObjetivo(UUID objectiveId) {
        return checkInItemRepository.findByObjectiveIdOrderByCheckInFechaDesc(objectiveId).stream()
                .map(mapper::toCheckInItemResponse)
                .toList();
    }
}

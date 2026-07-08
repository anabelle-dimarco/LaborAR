package com.laborar.permissions.service.impl;

import com.laborar.permissions.client.AttendanceClient;
import com.laborar.permissions.client.EmployeeClient;
import com.laborar.permissions.dto.CreatePermissionRequest;
import com.laborar.permissions.dto.PageResponse;
import com.laborar.permissions.dto.PermissionResponse;
import com.laborar.permissions.dto.RegisterRecoveryRequest;
import com.laborar.permissions.exception.BusinessException;
import com.laborar.permissions.exception.ResourceNotFoundException;
import com.laborar.permissions.mapper.PermissionMapper;
import com.laborar.permissions.model.LeaveBalance;
import com.laborar.permissions.model.PermissionRequest;
import com.laborar.permissions.model.PermissionType;
import com.laborar.permissions.model.RecuperacionHoras;
import com.laborar.permissions.model.enums.DuracionPermiso;
import com.laborar.permissions.model.enums.EstadoPermiso;
import com.laborar.permissions.repository.LeaveBalanceRepository;
import com.laborar.permissions.repository.PermissionRequestRepository;
import com.laborar.permissions.repository.PermissionTypeRepository;
import com.laborar.permissions.repository.spec.PermissionSpecifications;
import com.laborar.permissions.service.PermissionService;
import com.laborar.permissions.util.DiasHabiles;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.UUID;

/**
 * Implementación de las solicitudes de permiso: validaciones, saldo, auto-aprobación 48h,
 * aprobación/rechazo y recuperación de horas. Al aprobar un permiso día-based, marca los días en MS-2.
 * Capa: service (aplicación / negocio).
 */
@Service
public class PermissionServiceImpl implements PermissionService {

    private final PermissionRequestRepository requestRepository;
    private final PermissionTypeRepository typeRepository;
    private final LeaveBalanceRepository balanceRepository;
    private final PermissionMapper mapper;
    private final EmployeeClient employeeClient;
    private final AttendanceClient attendanceClient;

    public PermissionServiceImpl(PermissionRequestRepository requestRepository,
                                 PermissionTypeRepository typeRepository,
                                 LeaveBalanceRepository balanceRepository,
                                 PermissionMapper mapper,
                                 EmployeeClient employeeClient,
                                 AttendanceClient attendanceClient) {
        this.requestRepository = requestRepository;
        this.typeRepository = typeRepository;
        this.balanceRepository = balanceRepository;
        this.mapper = mapper;
        this.employeeClient = employeeClient;
        this.attendanceClient = attendanceClient;
    }

    @Override
    @Transactional
    public PermissionResponse solicitar(UUID employeeId, CreatePermissionRequest req) {
        PermissionType tipo = typeRepository.findById(req.tipoId())
                .filter(PermissionType::isActivo)
                .orElseThrow(() -> new ResourceNotFoundException("Tipo de permiso", req.tipoId()));

        if (!employeeClient.existe(employeeId)) {
            throw new ResourceNotFoundException("Empleado", employeeId);
        }

        LocalDate desde = req.fechaDesde();
        LocalDate hasta = resolverHasta(req);
        validarDuracion(req, desde);

        int diasHabiles = 0;
        if (req.duracion() != DuracionPermiso.HORAS) {
            diasHabiles = (int) DiasHabiles.contar(desde, hasta);
            if (diasHabiles == 0) {
                throw new BusinessException("El permiso no incluye días hábiles (sáb/dom no cuentan)");
            }
        }

        if (tipo.isRequiereAdjunto() && req.adjuntoDocumentId() == null) {
            throw new BusinessException("Este tipo de permiso requiere adjuntar un justificativo");
        }

        if (tipo.isConsumeDias()) {
            LeaveBalance balance = balanceRepository
                    .findByEmployeeIdAndAnio(employeeId, desde.getYear())
                    .orElseThrow(() -> new BusinessException(
                            "No hay banco de días cargado para el año " + desde.getYear()));
            if (balance.getDiasDisponibles() < diasHabiles) {
                throw new BusinessException("Saldo insuficiente: %d disponibles, %d solicitados"
                        .formatted(balance.getDiasDisponibles(), diasHabiles));
            }
        }

        PermissionRequest pr = new PermissionRequest();
        pr.setEmployeeId(employeeId);
        pr.setTipo(tipo);
        pr.setDuracion(req.duracion());
        pr.setFechaDesde(desde);
        pr.setFechaHasta(hasta);
        pr.setHorasSolicitadas(req.duracion() == DuracionPermiso.HORAS ? req.horasSolicitadas() : null);
        pr.setDetalles(req.detalles());
        pr.setAdjuntoDocumentId(req.adjuntoDocumentId());
        pr.setEstado(EstadoPermiso.PENDIENTE);
        if (tipo.isRecuperable() && req.duracion() == DuracionPermiso.HORAS) {
            pr.setHorasARecuperar(req.horasSolicitadas());
        }

        boolean autoAprobado = tipo.isAutoAprobable() && cumpleAntelacion48h(desde);
        if (autoAprobado) {
            aplicarAprobacion(pr, null); // aprobadorId null = auto-aprobado por el sistema
        }

        // saveAndFlush fuerza el INSERT para que @CreationTimestamp (fechaEmisión) quede poblado
        // en la respuesta de creación.
        PermissionRequest guardado = requestRepository.saveAndFlush(pr);
        if (autoAprobado) {
            marcarEnAsistencia(guardado);
        }
        return mapper.toResponse(guardado);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PermissionResponse> misSolicitudes(UUID employeeId, Pageable pageable) {
        return PageResponse.from(requestRepository
                .findByEmployeeIdOrderByCreatedAtDesc(employeeId, pageable)
                .map(mapper::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PermissionResponse> bandeja(EstadoPermiso estado, String search, Pageable pageable) {
        Specification<PermissionRequest> spec = Specification
                .where(PermissionSpecifications.estado(estado))
                .and(PermissionSpecifications.search(search));
        return PageResponse.from(requestRepository.findAll(spec, pageable).map(mapper::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public PermissionResponse getById(UUID id) {
        return mapper.toResponse(findRequest(id));
    }

    @Override
    @Transactional
    public PermissionResponse aprobar(UUID id, UUID aprobadorId) {
        PermissionRequest pr = findRequest(id);
        exigirPendiente(pr);
        aplicarAprobacion(pr, aprobadorId);
        PermissionRequest guardado = requestRepository.save(pr);
        marcarEnAsistencia(guardado);
        return mapper.toResponse(guardado);
    }

    @Override
    @Transactional
    public PermissionResponse rechazar(UUID id, UUID aprobadorId, String motivo) {
        PermissionRequest pr = findRequest(id);
        exigirPendiente(pr);
        pr.setEstado(EstadoPermiso.RECHAZADO);
        pr.setAprobadorId(aprobadorId);
        pr.setMotivoRechazo(motivo);
        return mapper.toResponse(requestRepository.save(pr));
    }

    @Override
    @Transactional
    public PermissionResponse registrarRecuperacion(UUID id, RegisterRecoveryRequest request, UUID registradoPorId) {
        PermissionRequest pr = findRequest(id);
        if (pr.getEstado() != EstadoPermiso.APROBADO) {
            throw new BusinessException("Solo se registran recuperaciones de permisos aprobados");
        }
        if (pr.getHorasARecuperar() == null) {
            throw new BusinessException("Este permiso no tiene horas a recuperar");
        }
        int total = pr.getHorasRecuperadas() + request.horas();
        if (total > pr.getHorasARecuperar()) {
            throw new BusinessException("Excede las horas a recuperar (%d de %d)"
                    .formatted(total, pr.getHorasARecuperar()));
        }

        // Se registra el evento (día + horas). La fecha puede ser fin de semana (recuperación permitida).
        RecuperacionHoras evento = new RecuperacionHoras();
        evento.setPermissionRequest(pr);
        evento.setFecha(request.fecha());
        evento.setHoras(request.horas());
        evento.setRegistradoPorId(registradoPorId);
        pr.getRecuperaciones().add(evento);
        pr.setHorasRecuperadas(total);

        return mapper.toResponse(requestRepository.save(pr));
    }

    // ---------- helpers ----------

    private PermissionRequest findRequest(UUID id) {
        return requestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Solicitud", id));
    }

    private void exigirPendiente(PermissionRequest pr) {
        if (pr.getEstado() != EstadoPermiso.PENDIENTE) {
            throw new BusinessException("La solicitud no está pendiente (estado: " + pr.getEstado() + ")");
        }
    }

    private LocalDate resolverHasta(CreatePermissionRequest req) {
        if (req.duracion() == DuracionPermiso.VARIOS_DIAS) {
            if (req.fechaHasta() == null) {
                throw new BusinessException("VARIOS_DIAS requiere fechaHasta");
            }
            if (req.fechaHasta().isBefore(req.fechaDesde())) {
                throw new BusinessException("fechaHasta no puede ser anterior a fechaDesde");
            }
            return req.fechaHasta();
        }
        return req.fechaDesde();
    }

    private void validarDuracion(CreatePermissionRequest req, LocalDate desde) {
        if (req.duracion() == DuracionPermiso.HORAS
                && (req.horasSolicitadas() == null || req.horasSolicitadas() <= 0)) {
            throw new BusinessException("La duración HORAS requiere horasSolicitadas > 0");
        }
        // Para permisos de un día, el día debe ser hábil.
        if (req.duracion() != DuracionPermiso.VARIOS_DIAS && !DiasHabiles.esHabil(desde)) {
            throw new BusinessException("El permiso debe pedirse en un día hábil (sáb/dom no válidos)");
        }
    }

    private boolean cumpleAntelacion48h(LocalDate fechaDesde) {
        Instant ahora = Instant.now();
        Instant inicio = fechaDesde.atStartOfDay(ZoneOffset.UTC).toInstant();
        return Duration.between(ahora, inicio).toHours() >= 48;
    }

    /** Efectos DB de la aprobación: estado, consumo de saldo y días consumidos. */
    private void aplicarAprobacion(PermissionRequest pr, UUID aprobadorId) {
        pr.setEstado(EstadoPermiso.APROBADO);
        pr.setAprobadorId(aprobadorId);

        if (pr.getTipo().isConsumeDias() && pr.getDuracion() != DuracionPermiso.HORAS) {
            int dias = (int) DiasHabiles.contar(pr.getFechaDesde(), pr.getFechaHasta());
            LeaveBalance balance = balanceRepository
                    .findByEmployeeIdAndAnio(pr.getEmployeeId(), pr.getFechaDesde().getYear())
                    .orElseThrow(() -> new BusinessException("No hay banco de días cargado"));
            if (balance.getDiasDisponibles() < dias) {
                throw new BusinessException("Saldo insuficiente al aprobar");
            }
            balance.setDiasConsumidos(balance.getDiasConsumidos() + dias);
            balanceRepository.save(balance);
            pr.setDiasConsumidos(dias);
        }
    }

    /** Efecto cross-MS (best-effort): marca los días como LICENCIA en el calendario de MS-2. */
    private void marcarEnAsistencia(PermissionRequest pr) {
        if (pr.getEstado() == EstadoPermiso.APROBADO && pr.getDuracion() != DuracionPermiso.HORAS) {
            for (LocalDate dia : DiasHabiles.entre(pr.getFechaDesde(), pr.getFechaHasta())) {
                attendanceClient.marcarDiaLicencia(pr.getEmployeeId(), dia);
            }
        }
    }
}

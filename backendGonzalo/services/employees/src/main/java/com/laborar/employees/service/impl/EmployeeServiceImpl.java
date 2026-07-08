package com.laborar.employees.service.impl;

import com.laborar.employees.dto.CreateEmployeeRequest;
import com.laborar.employees.dto.EmployeeDossierResponse;
import com.laborar.employees.dto.EmployeeResponse;
import com.laborar.employees.dto.EmployeeSummaryResponse;
import com.laborar.employees.dto.PageResponse;
import com.laborar.employees.dto.UpdateEmployeeRequest;
import com.laborar.employees.exception.BusinessException;
import com.laborar.employees.exception.ResourceNotFoundException;
import com.laborar.employees.mapper.EmployeeMapper;
import com.laborar.employees.model.Area;
import com.laborar.employees.model.Employee;
import com.laborar.employees.model.enums.EstadoEmpleado;
import com.laborar.employees.model.enums.Pais;
import com.laborar.employees.repository.AreaRepository;
import com.laborar.employees.repository.EmployeeRepository;
import com.laborar.employees.repository.spec.EmployeeSpecifications;
import com.laborar.employees.service.DocumentService;
import com.laborar.employees.service.EmployeeService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Implementación de los casos de uso de empleados.
 * Aquí viven las reglas (unicidad de legajo/email, resolución de relaciones) y las transacciones.
 * Capa: service (aplicación / negocio).
 */
@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final AreaRepository areaRepository;
    private final EmployeeMapper employeeMapper;
    private final DocumentService documentService;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository,
                               AreaRepository areaRepository,
                               EmployeeMapper employeeMapper,
                               DocumentService documentService) {
        this.employeeRepository = employeeRepository;
        this.areaRepository = areaRepository;
        this.employeeMapper = employeeMapper;
        this.documentService = documentService;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<EmployeeSummaryResponse> list(UUID areaId,
                                                      UUID supervisorId,
                                                      EstadoEmpleado estado,
                                                      String search,
                                                      Pageable pageable) {
        Specification<Employee> spec = Specification
                .where(EmployeeSpecifications.areaId(areaId))
                .and(EmployeeSpecifications.supervisorId(supervisorId))
                .and(EmployeeSpecifications.estado(estado))
                .and(EmployeeSpecifications.search(search));

        return PageResponse.from(
                employeeRepository.findAll(spec, pageable).map(employeeMapper::toSummary));
    }

    @Override
    @Transactional(readOnly = true)
    public java.util.List<EmployeeSummaryResponse> listAll() {
        return employeeRepository.findAll().stream().map(employeeMapper::toSummary).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse getById(UUID id) {
        return employeeMapper.toResponse(findEmployee(id));
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeDossierResponse getDossier(UUID id) {
        EmployeeResponse empleado = employeeMapper.toResponse(findEmployee(id));
        return new EmployeeDossierResponse(empleado, documentService.listByEmployee(id));
    }

    @Override
    @Transactional
    public EmployeeResponse create(CreateEmployeeRequest request) {
        if (employeeRepository.existsByLegajo(request.legajo())) {
            throw new BusinessException("Ya existe un empleado con el legajo " + request.legajo());
        }
        if (request.email() != null && employeeRepository.existsByEmail(request.email())) {
            throw new BusinessException("Ya existe un empleado con el email " + request.email());
        }

        Employee employee = new Employee();
        employee.setLegajo(request.legajo());
        employee.setNombreCompleto(request.nombreCompleto());
        employee.setCargo(request.cargo());
        employee.setArea(resolveArea(request.areaId()));
        employee.setSupervisor(resolveSupervisor(request.supervisorId()));
        employee.setModalidad(request.modalidad());
        employee.setEstado(EstadoEmpleado.ACTIVO);
        employee.setDni(request.dni());
        employee.setCuil(request.cuil());
        employee.setEmail(request.email());
        employee.setTelefono(request.telefono());
        employee.setUbicacion(request.ubicacion());
        employee.setFechaIngreso(request.fechaIngreso());
        employee.setFotoUrl(request.fotoUrl());
        employee.setEquipo(request.equipo());
        employee.setPais(request.pais());
        employee.setZonaHoraria(resolveZonaHoraria(request.pais(), request.zonaHoraria()));
        employee.setHorasSemanales(request.horasSemanales());
        employee.setTurno(request.turno());

        return employeeMapper.toResponse(employeeRepository.save(employee));
    }

    @Override
    @Transactional
    public EmployeeResponse update(UUID id, UpdateEmployeeRequest request) {
        Employee employee = findEmployee(id);

        // Semántica PATCH: solo se aplican los campos provistos (no nulos).
        if (request.nombreCompleto() != null) employee.setNombreCompleto(request.nombreCompleto());
        if (request.cargo() != null) employee.setCargo(request.cargo());
        if (request.areaId() != null) employee.setArea(resolveArea(request.areaId()));
        if (request.supervisorId() != null) employee.setSupervisor(resolveSupervisor(request.supervisorId()));
        if (request.modalidad() != null) employee.setModalidad(request.modalidad());
        if (request.estado() != null) employee.setEstado(request.estado());
        if (request.email() != null) employee.setEmail(request.email());
        if (request.telefono() != null) employee.setTelefono(request.telefono());
        if (request.ubicacion() != null) employee.setUbicacion(request.ubicacion());
        if (request.fechaIngreso() != null) employee.setFechaIngreso(request.fechaIngreso());
        if (request.fotoUrl() != null) employee.setFotoUrl(request.fotoUrl());
        if (request.equipo() != null) employee.setEquipo(request.equipo());
        if (request.pais() != null) {
            employee.setPais(request.pais());
            // Si no se envía override de zona, re-derivar del nuevo país.
            if (request.zonaHoraria() == null) {
                employee.setZonaHoraria(request.pais().getZonaHorariaDefault());
            }
        }
        if (request.zonaHoraria() != null) employee.setZonaHoraria(request.zonaHoraria());
        if (request.horasSemanales() != null) employee.setHorasSemanales(request.horasSemanales());
        if (request.turno() != null) employee.setTurno(request.turno());

        return employeeMapper.toResponse(employeeRepository.save(employee));
    }

    // ---------- helpers privados (resolución de relaciones) ----------

    private Employee findEmployee(UUID id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Empleado", id));
    }

    private Area resolveArea(UUID areaId) {
        if (areaId == null) {
            return null;
        }
        return areaRepository.findById(areaId)
                .orElseThrow(() -> new ResourceNotFoundException("Área", areaId));
    }

    private Employee resolveSupervisor(UUID supervisorId) {
        if (supervisorId == null) {
            return null;
        }
        return employeeRepository.findById(supervisorId)
                .orElseThrow(() -> new ResourceNotFoundException("Supervisor", supervisorId));
    }

    /** Usa la zona horaria explícita si viene; si no, la deriva del país (mapa LATAM). */
    private String resolveZonaHoraria(Pais pais, String zonaHorariaOverride) {
        if (zonaHorariaOverride != null && !zonaHorariaOverride.isBlank()) {
            return zonaHorariaOverride;
        }
        return pais != null ? pais.getZonaHorariaDefault() : null;
    }
}

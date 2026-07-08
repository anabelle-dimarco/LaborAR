package com.laborar.employees.service;

import com.laborar.employees.dto.CreateEmployeeRequest;
import com.laborar.employees.dto.EmployeeDossierResponse;
import com.laborar.employees.dto.EmployeeResponse;
import com.laborar.employees.dto.EmployeeSummaryResponse;
import com.laborar.employees.dto.PageResponse;
import com.laborar.employees.dto.UpdateEmployeeRequest;
import com.laborar.employees.model.enums.EstadoEmpleado;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

/**
 * Casos de uso del directorio de empleados.
 * Capa: service (aplicación / negocio). Define el contrato; la implementación lleva las reglas.
 */
public interface EmployeeService {

    PageResponse<EmployeeSummaryResponse> list(UUID areaId,
                                               UUID supervisorId,
                                               EstadoEmpleado estado,
                                               String search,
                                               Pageable pageable);

    /** Listado completo (sin paginar), para consumo de MS-5 analytics. */
    java.util.List<EmployeeSummaryResponse> listAll();

    EmployeeResponse getById(UUID id);

    /** Expediente completo: datos del empleado + sus documentos (datos propios del MS-1). */
    EmployeeDossierResponse getDossier(UUID id);

    EmployeeResponse create(CreateEmployeeRequest request);

    EmployeeResponse update(UUID id, UpdateEmployeeRequest request);
}

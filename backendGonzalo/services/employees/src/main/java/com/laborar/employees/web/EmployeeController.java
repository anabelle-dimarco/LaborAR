package com.laborar.employees.web;

import com.laborar.employees.dto.CreateEmployeeRequest;
import com.laborar.employees.dto.EmployeeDossierResponse;
import com.laborar.employees.dto.EmployeeResponse;
import com.laborar.employees.dto.EmployeeSummaryResponse;
import com.laborar.employees.dto.PageResponse;
import com.laborar.employees.dto.UpdateEmployeeRequest;
import com.laborar.employees.model.enums.EstadoEmpleado;
import com.laborar.employees.security.CurrentUser;
import com.laborar.employees.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Endpoints REST del directorio de empleados (§3.2 del blueprint).
 * Capa: web (presentación). Solo recibe/valida y delega al service; sin lógica de negocio.
 */
@RestController
@RequestMapping("/api/v1/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    /** GET /api/v1/employees?area=&supervisor=&estado=&search=&page=&size= */
    @GetMapping
    @PreAuthorize("hasAnyRole('SUPERVISOR','RRHH','DIRECCION')")
    public PageResponse<EmployeeSummaryResponse> list(
            @RequestParam(name = "area", required = false) UUID areaId,
            @RequestParam(name = "supervisor", required = false) UUID supervisorId,
            @RequestParam(name = "estado", required = false) EstadoEmpleado estado,
            @RequestParam(name = "search", required = false) String search,
            Pageable pageable) {
        return employeeService.list(areaId, supervisorId, estado, search, pageable);
    }

    /** GET /api/v1/employees/all — listado completo (sin paginar), para MS-5 analytics (rrhh/dirección). */
    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('RRHH','DIRECCION')")
    public java.util.List<EmployeeSummaryResponse> listAll() {
        return employeeService.listAll();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ASESOR','SUPERVISOR','RRHH','DIRECCION')")
    public EmployeeResponse getById(@PathVariable UUID id) {
        CurrentUser.assertOwnEmployeeIfAsesor(id);   // 🟦 el asesor solo ve su propio legajo
        return employeeService.getById(id);
    }

    /** GET /api/v1/employees/{id}/dossier — expediente: datos del empleado + sus documentos. */
    @GetMapping("/{id}/dossier")
    @PreAuthorize("hasAnyRole('SUPERVISOR','RRHH','DIRECCION')")
    public EmployeeDossierResponse getDossier(@PathVariable UUID id) {
        return employeeService.getDossier(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('RRHH')")
    public EmployeeResponse create(@Valid @RequestBody CreateEmployeeRequest request) {
        return employeeService.create(request);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('RRHH')")
    public EmployeeResponse update(@PathVariable UUID id,
                                   @Valid @RequestBody UpdateEmployeeRequest request) {
        return employeeService.update(id, request);
    }
}

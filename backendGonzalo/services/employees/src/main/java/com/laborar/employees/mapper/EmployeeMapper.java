package com.laborar.employees.mapper;

import com.laborar.employees.dto.EmployeeResponse;
import com.laborar.employees.dto.EmployeeSummaryResponse;
import com.laborar.employees.model.Employee;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Conversión Employee → DTOs de salida. MapStruct genera la implementación en compilación.
 * Capa: mapper (conversión). Sin lógica de negocio.
 */
@Mapper(componentModel = "spring")
public interface EmployeeMapper {

    @Mapping(target = "areaId", source = "area.id")
    @Mapping(target = "areaNombre", source = "area.nombre")
    @Mapping(target = "supervisorId", source = "supervisor.id")
    @Mapping(target = "supervisorNombre", source = "supervisor.nombreCompleto")
    EmployeeResponse toResponse(Employee employee);

    @Mapping(target = "areaId", source = "area.id")
    @Mapping(target = "areaNombre", source = "area.nombre")
    @Mapping(target = "supervisorNombre", source = "supervisor.nombreCompleto")
    EmployeeSummaryResponse toSummary(Employee employee);
}

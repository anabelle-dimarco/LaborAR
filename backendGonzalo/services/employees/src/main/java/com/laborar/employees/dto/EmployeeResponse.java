package com.laborar.employees.dto;

import com.laborar.employees.model.enums.EstadoEmpleado;
import com.laborar.employees.model.enums.Modalidad;
import com.laborar.employees.model.enums.Pais;
import com.laborar.employees.model.enums.Turno;

import java.time.LocalDate;
import java.util.UUID;

/**
 * DTO de salida con el detalle de un empleado (perfil).
 * Capa: dto (contrato). Nunca se expone la entidad JPA directamente.
 */
public record EmployeeResponse(
        UUID id,
        String legajo,
        String nombreCompleto,
        String cargo,
        UUID areaId,
        String areaNombre,
        UUID supervisorId,
        String supervisorNombre,
        Modalidad modalidad,
        EstadoEmpleado estado,
        String dni,
        String cuil,
        String email,
        String telefono,
        String ubicacion,
        LocalDate fechaIngreso,
        String fotoUrl,
        String equipo,
        Pais pais,
        String zonaHoraria,
        Integer horasSemanales,
        Turno turno
) {
}

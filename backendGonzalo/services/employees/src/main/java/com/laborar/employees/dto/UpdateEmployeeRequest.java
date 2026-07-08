package com.laborar.employees.dto;

import com.laborar.employees.model.enums.EstadoEmpleado;
import com.laborar.employees.model.enums.Modalidad;
import com.laborar.employees.model.enums.Pais;
import com.laborar.employees.model.enums.Turno;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;
import java.util.UUID;

/**
 * DTO de entrada para actualización parcial de un empleado ("Editar Perfil").
 * Todos los campos son opcionales: solo se aplican los no nulos (semántica PATCH).
 * Capa: dto (contrato).
 */
public record UpdateEmployeeRequest(

        String nombreCompleto,
        String cargo,
        UUID areaId,
        UUID supervisorId,
        Modalidad modalidad,
        EstadoEmpleado estado,
        @Email(message = "Email inválido")
        String email,
        String telefono,
        String ubicacion,
        LocalDate fechaIngreso,
        String fotoUrl,
        String equipo,
        Pais pais,
        String zonaHoraria,
        @Positive(message = "Las horas semanales deben ser positivas")
        Integer horasSemanales,
        Turno turno
) {
}

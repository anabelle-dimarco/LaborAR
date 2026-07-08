package com.laborar.employees.dto;

import com.laborar.employees.model.enums.Modalidad;
import com.laborar.employees.model.enums.Pais;
import com.laborar.employees.model.enums.Turno;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;
import java.util.UUID;

/**
 * DTO de entrada para crear un empleado ("Añadir Empleado").
 * Capa: dto (contrato). La validación se aplica en la capa web con {@code @Valid}.
 */
public record CreateEmployeeRequest(

        @NotBlank(message = "El legajo es obligatorio")
        String legajo,

        @NotBlank(message = "El nombre completo es obligatorio")
        String nombreCompleto,

        String cargo,

        UUID areaId,

        UUID supervisorId,

        Modalidad modalidad,

        @Pattern(regexp = "\\d{7,8}", message = "DNI inválido (7 u 8 dígitos)")
        String dni,

        @Pattern(regexp = "\\d{2}-\\d{7,8}-\\d", message = "CUIL inválido (formato NN-NNNNNNNN-N)")
        String cuil,

        @Email(message = "Email inválido")
        String email,

        String telefono,

        String ubicacion,

        LocalDate fechaIngreso,

        String fotoUrl,

        String equipo,

        Pais pais,

        /** Opcional: si no se envía, se deriva del país. */
        String zonaHoraria,

        @Positive(message = "Las horas semanales deben ser positivas")
        Integer horasSemanales,

        Turno turno
) {
}

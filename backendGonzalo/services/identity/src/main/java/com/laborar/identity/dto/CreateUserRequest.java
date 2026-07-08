package com.laborar.identity.dto;

import com.laborar.identity.model.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/** Alta de usuario (la hace RRHH/Dirección). Capa: dto (contrato). */
public record CreateUserRequest(
        @NotBlank @Email String email,
        @NotBlank @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres") String password,
        @NotNull Role role,
        /** Empleado de MS-1 asociado (opcional para cuentas sin legajo). */
        UUID employeeId
) {
}

package com.laborar.identity.dto;

import com.laborar.identity.model.User;
import com.laborar.identity.model.enums.Role;

import java.util.UUID;

/** Representación pública de un usuario (nunca incluye el hash). Capa: dto (contrato). */
public record UserResponse(
        UUID id,
        String email,
        Role role,
        UUID employeeId,
        boolean activo
) {
    public static UserResponse from(User u) {
        return new UserResponse(u.getId(), u.getEmail(), u.getRole(), u.getEmployeeId(), u.isActivo());
    }
}

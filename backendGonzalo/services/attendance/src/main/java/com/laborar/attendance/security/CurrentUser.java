package com.laborar.attendance.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.Objects;
import java.util.UUID;

/**
 * Acceso tipado a la identidad del usuario autenticado (claims del JWT ya validado).
 * Los IDs de "quién soy" salen SIEMPRE de acá, nunca del body del request (RN-A2). Capa: security.
 */
public final class CurrentUser {

    public static final String ASESOR = "ASESOR";
    public static final String SUPERVISOR = "SUPERVISOR";
    public static final String RRHH = "RRHH";
    public static final String DIRECCION = "DIRECCION";

    private CurrentUser() {
    }

    private static Jwt jwt() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth instanceof JwtAuthenticationToken token) {
            return token.getToken();
        }
        throw new AccessDeniedException("No hay un usuario autenticado");
    }

    public static UUID userId() {
        return UUID.fromString(jwt().getSubject());
    }

    public static String role() {
        return jwt().getClaimAsString("role");
    }

    /** Empleado (MS-1) asociado al usuario; null para cuentas sin legajo (ej. dirección). */
    public static UUID employeeId() {
        String value = jwt().getClaimAsString("employeeId");
        return value == null ? null : UUID.fromString(value);
    }

    /** Empleado del token, exigiendo que exista (para fichaje: el usuario debe tener legajo). */
    public static UUID requireEmployeeId() {
        UUID id = employeeId();
        if (id == null) {
            throw new AccessDeniedException("Tu usuario no tiene un legajo asociado");
        }
        return id;
    }

    public static boolean hasRole(String role) {
        return role.equals(role());
    }

    /** Ownership 🟦 "propio": un ASESOR solo puede operar sobre su propio legajo. */
    public static void assertOwnEmployeeIfAsesor(UUID targetEmployeeId) {
        if (ASESOR.equals(role()) && !Objects.equals(employeeId(), targetEmployeeId)) {
            throw new AccessDeniedException("Solo podés acceder a tus propios datos");
        }
    }
}

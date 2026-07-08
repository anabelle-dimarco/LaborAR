package com.laborar.employees.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.UUID;

/**
 * Acceso tipado a la identidad del usuario autenticado (claims del JWT ya validado).
 * Los IDs de "quién soy" salen SIEMPRE de acá, nunca del body del request. Capa: security (transversal).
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

    /** ID del usuario (tabla app_user del identity). */
    public static UUID userId() {
        return UUID.fromString(jwt().getSubject());
    }

    /** Rol del usuario (ASESOR/SUPERVISOR/RRHH/DIRECCION). */
    public static String role() {
        return jwt().getClaimAsString("role");
    }

    /** Empleado (MS-1) asociado al usuario; null para cuentas sin legajo (ej. dirección). */
    public static UUID employeeId() {
        String value = jwt().getClaimAsString("employeeId");
        return value == null ? null : UUID.fromString(value);
    }

    public static boolean hasRole(String role) {
        return role.equals(role());
    }

    /**
     * Ownership 🟦 "propio": un ASESOR solo puede operar sobre su propio legajo.
     * Los demás roles (supervisor/rrhh/dirección) pasan (su alcance es más amplio).
     */
    public static void assertOwnEmployeeIfAsesor(UUID targetEmployeeId) {
        if (ASESOR.equals(role()) && !java.util.Objects.equals(employeeId(), targetEmployeeId)) {
            throw new AccessDeniedException("Solo podés acceder a tus propios datos");
        }
    }
}

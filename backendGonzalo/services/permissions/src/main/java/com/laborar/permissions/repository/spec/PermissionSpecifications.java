package com.laborar.permissions.repository.spec;

import com.laborar.permissions.model.PermissionRequest;
import com.laborar.permissions.model.enums.EstadoPermiso;
import org.springframework.data.jpa.domain.Specification;

/**
 * Criterios reutilizables para filtrar la bandeja de solicitudes.
 * Capa: repository (persistencia).
 */
public final class PermissionSpecifications {

    private PermissionSpecifications() {
    }

    public static Specification<PermissionRequest> estado(EstadoPermiso estado) {
        return (root, query, cb) -> estado == null ? null : cb.equal(root.get("estado"), estado);
    }

    /** Búsqueda por nombre del tipo (case-insensitive, contains). */
    public static Specification<PermissionRequest> search(String text) {
        return (root, query, cb) -> {
            if (text == null || text.isBlank()) {
                return null;
            }
            return cb.like(cb.lower(root.get("tipo").get("nombre")), "%" + text.toLowerCase() + "%");
        };
    }
}

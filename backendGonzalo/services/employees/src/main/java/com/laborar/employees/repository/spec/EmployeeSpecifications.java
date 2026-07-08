package com.laborar.employees.repository.spec;

import com.laborar.employees.model.Employee;
import com.laborar.employees.model.enums.EstadoEmpleado;
import org.springframework.data.jpa.domain.Specification;

import java.util.UUID;

/**
 * Specifications (criterios) reutilizables para filtrar empleados de forma dinámica.
 * Mantiene la query fuera del service y del repository.
 * Capa: repository (persistencia).
 */
public final class EmployeeSpecifications {

    private EmployeeSpecifications() {
    }

    public static Specification<Employee> areaId(UUID areaId) {
        return (root, query, cb) ->
                areaId == null ? null : cb.equal(root.get("area").get("id"), areaId);
    }

    public static Specification<Employee> supervisorId(UUID supervisorId) {
        return (root, query, cb) ->
                supervisorId == null ? null : cb.equal(root.get("supervisor").get("id"), supervisorId);
    }

    public static Specification<Employee> estado(EstadoEmpleado estado) {
        return (root, query, cb) ->
                estado == null ? null : cb.equal(root.get("estado"), estado);
    }

    /** Búsqueda por nombre, legajo o DNI (case-insensitive, contains). */
    public static Specification<Employee> search(String text) {
        return (root, query, cb) -> {
            if (text == null || text.isBlank()) {
                return null;
            }
            String like = "%" + text.toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("nombreCompleto")), like),
                    cb.like(cb.lower(root.get("legajo")), like),
                    cb.like(cb.lower(root.get("dni")), like)
            );
        };
    }
}

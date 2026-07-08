package com.laborar.okrs.repository.spec;

import com.laborar.okrs.model.Task;
import com.laborar.okrs.model.enums.EstadoTarea;
import org.springframework.data.jpa.domain.Specification;

import java.util.UUID;

/** Criterios de filtro para tareas. Capa: repository (persistencia). */
public final class TaskSpecifications {

    private TaskSpecifications() {
    }

    public static Specification<Task> assigneeId(UUID assigneeId) {
        return (root, query, cb) -> assigneeId == null ? null : cb.equal(root.get("assigneeId"), assigneeId);
    }

    public static Specification<Task> objectiveId(UUID objectiveId) {
        return (root, query, cb) -> objectiveId == null ? null : cb.equal(root.get("objective").get("id"), objectiveId);
    }

    public static Specification<Task> estado(EstadoTarea estado) {
        return (root, query, cb) -> estado == null ? null : cb.equal(root.get("estado"), estado);
    }
}

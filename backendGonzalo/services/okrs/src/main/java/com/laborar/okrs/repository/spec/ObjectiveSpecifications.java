package com.laborar.okrs.repository.spec;

import com.laborar.okrs.model.Objective;
import org.springframework.data.jpa.domain.Specification;

import java.util.UUID;

/** Criterios de filtro para objetivos. Capa: repository (persistencia). */
public final class ObjectiveSpecifications {

    private ObjectiveSpecifications() {
    }

    public static Specification<Objective> periodId(UUID periodId) {
        return (root, query, cb) -> periodId == null ? null : cb.equal(root.get("period").get("id"), periodId);
    }

    public static Specification<Objective> ownerId(UUID ownerId) {
        return (root, query, cb) -> ownerId == null ? null : cb.equal(root.get("ownerId"), ownerId);
    }
}

package com.laborar.okrs.repository;

import com.laborar.okrs.model.Objective;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

/** Acceso a datos de {@link Objective}. Capa: repository (persistencia). */
public interface ObjectiveRepository
        extends JpaRepository<Objective, UUID>, JpaSpecificationExecutor<Objective> {
}

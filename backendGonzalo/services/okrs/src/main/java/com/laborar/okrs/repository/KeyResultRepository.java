package com.laborar.okrs.repository;

import com.laborar.okrs.model.KeyResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/** Acceso a datos de {@link KeyResult}. Capa: repository (persistencia). */
public interface KeyResultRepository extends JpaRepository<KeyResult, UUID> {
    List<KeyResult> findByObjectiveId(UUID objectiveId);
}

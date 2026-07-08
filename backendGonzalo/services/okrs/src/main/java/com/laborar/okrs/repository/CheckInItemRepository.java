package com.laborar.okrs.repository;

import com.laborar.okrs.model.CheckInItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/** Acceso a datos de {@link CheckInItem}. Capa: repository (persistencia). */
public interface CheckInItemRepository extends JpaRepository<CheckInItem, UUID> {

    /** Historial de avances de un objetivo (tendencia), más recientes primero. */
    List<CheckInItem> findByObjectiveIdOrderByCheckInFechaDesc(UUID objectiveId);
}

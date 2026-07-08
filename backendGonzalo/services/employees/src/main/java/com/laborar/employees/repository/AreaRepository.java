package com.laborar.employees.repository;

import com.laborar.employees.model.Area;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/**
 * Acceso a datos de {@link Area}.
 * Capa: repository (persistencia).
 */
public interface AreaRepository extends JpaRepository<Area, UUID> {

    /** Áreas raíz (sin padre) — punto de entrada del organigrama. */
    List<Area> findByParentIsNull();

    /** Hijas directas de un área. */
    List<Area> findByParentId(UUID parentId);
}

package com.laborar.okrs.repository;

import com.laborar.okrs.model.CheckIn;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/** Acceso a datos de {@link CheckIn}. Capa: repository (persistencia). */
public interface CheckInRepository extends JpaRepository<CheckIn, UUID> {
    Page<CheckIn> findByAutorIdOrderByFechaDesc(UUID autorId, Pageable pageable);
}

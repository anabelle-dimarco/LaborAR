package com.laborar.employees.repository;

import com.laborar.employees.model.Document;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/**
 * Acceso a datos de {@link Document}.
 * Capa: repository (persistencia).
 */
public interface DocumentRepository extends JpaRepository<Document, UUID> {

    List<Document> findByEmployeeId(UUID employeeId);
}

package com.laborar.okrs.repository;

import com.laborar.okrs.model.Task;
import com.laborar.okrs.model.enums.EstadoTarea;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDate;
import java.util.UUID;

/** Acceso a datos de {@link Task}. Capa: repository (persistencia). */
public interface TaskRepository extends JpaRepository<Task, UUID>, JpaSpecificationExecutor<Task> {

    long countByEstado(EstadoTarea estado);

    /** Tareas próximas a vencer (con fecha límite en el rango) que no estén completadas. */
    long countByEstadoNotAndFechaLimiteBetween(EstadoTarea estado, LocalDate desde, LocalDate hasta);
}

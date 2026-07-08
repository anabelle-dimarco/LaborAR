package com.laborar.okrs.service;

import com.laborar.okrs.dto.CreateTaskRequest;
import com.laborar.okrs.dto.PageResponse;
import com.laborar.okrs.dto.TaskResponse;
import com.laborar.okrs.dto.TaskSummaryResponse;
import com.laborar.okrs.dto.UpdateTaskRequest;
import com.laborar.okrs.model.enums.EstadoTarea;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

/** Casos de uso de tareas. Capa: service (aplicación / negocio). */
public interface TaskService {

    TaskResponse crear(CreateTaskRequest request);

    PageResponse<TaskResponse> listar(UUID assigneeId, UUID objectiveId, EstadoTarea estado, Pageable pageable);

    TaskResponse getById(UUID id);

    TaskResponse actualizar(UUID id, UpdateTaskRequest request);

    TaskSummaryResponse resumen();
}

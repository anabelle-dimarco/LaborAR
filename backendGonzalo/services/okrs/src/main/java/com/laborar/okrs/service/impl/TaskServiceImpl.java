package com.laborar.okrs.service.impl;

import com.laborar.okrs.client.EmployeeClient;
import com.laborar.okrs.dto.CreateTaskRequest;
import com.laborar.okrs.dto.PageResponse;
import com.laborar.okrs.dto.TaskResponse;
import com.laborar.okrs.dto.TaskSummaryResponse;
import com.laborar.okrs.dto.UpdateTaskRequest;
import com.laborar.okrs.exception.ResourceNotFoundException;
import com.laborar.okrs.mapper.OkrsMapper;
import com.laborar.okrs.model.Objective;
import com.laborar.okrs.model.Task;
import com.laborar.okrs.model.enums.EstadoTarea;
import com.laborar.okrs.model.enums.Prioridad;
import com.laborar.okrs.repository.ObjectiveRepository;
import com.laborar.okrs.repository.TaskRepository;
import com.laborar.okrs.repository.spec.TaskSpecifications;
import com.laborar.okrs.service.TaskService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.UUID;

/** Implementación de tareas. Capa: service (aplicación / negocio). */
@Service
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final ObjectiveRepository objectiveRepository;
    private final OkrsMapper mapper;
    private final EmployeeClient employeeClient;

    public TaskServiceImpl(TaskRepository taskRepository,
                           ObjectiveRepository objectiveRepository,
                           OkrsMapper mapper,
                           EmployeeClient employeeClient) {
        this.taskRepository = taskRepository;
        this.objectiveRepository = objectiveRepository;
        this.mapper = mapper;
        this.employeeClient = employeeClient;
    }

    @Override
    @Transactional
    public TaskResponse crear(CreateTaskRequest req) {
        if (!employeeClient.existe(req.assigneeId())) {
            throw new ResourceNotFoundException("Empleado (responsable)", req.assigneeId());
        }
        Objective obj = objectiveRepository.findById(req.objectiveId())
                .orElseThrow(() -> new ResourceNotFoundException("Objetivo", req.objectiveId()));

        Task t = new Task();
        t.setTitulo(req.titulo());
        t.setDescripcion(req.descripcion());
        t.setAssigneeId(req.assigneeId());
        t.setObjective(obj);
        t.setEstado(req.estado() != null ? req.estado() : EstadoTarea.NO_INICIADO);
        t.setPrioridad(req.prioridad() != null ? req.prioridad() : Prioridad.MEDIA);
        t.setFechaLimite(req.fechaLimite());
        return mapper.toTaskResponse(taskRepository.save(t));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<TaskResponse> listar(UUID assigneeId, UUID objectiveId, EstadoTarea estado, Pageable pageable) {
        Specification<Task> spec = Specification
                .where(TaskSpecifications.assigneeId(assigneeId))
                .and(TaskSpecifications.objectiveId(objectiveId))
                .and(TaskSpecifications.estado(estado));
        return PageResponse.from(taskRepository.findAll(spec, pageable).map(mapper::toTaskResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public TaskResponse getById(UUID id) {
        return mapper.toTaskResponse(findTask(id));
    }

    @Override
    @Transactional
    public TaskResponse actualizar(UUID id, UpdateTaskRequest req) {
        Task t = findTask(id);
        if (req.titulo() != null) t.setTitulo(req.titulo());
        if (req.descripcion() != null) t.setDescripcion(req.descripcion());
        if (req.estado() != null) t.setEstado(req.estado());
        if (req.prioridad() != null) t.setPrioridad(req.prioridad());
        if (req.fechaLimite() != null) t.setFechaLimite(req.fechaLimite());
        if (req.assigneeId() != null) {
            if (!employeeClient.existe(req.assigneeId())) {
                throw new ResourceNotFoundException("Empleado (responsable)", req.assigneeId());
            }
            t.setAssigneeId(req.assigneeId());
        }
        return mapper.toTaskResponse(taskRepository.save(t));
    }

    @Override
    @Transactional(readOnly = true)
    public TaskSummaryResponse resumen() {
        LocalDate hoy = LocalDate.now(ZoneOffset.UTC);
        long total = taskRepository.count();
        long completadas = taskRepository.countByEstado(EstadoTarea.COMPLETADO);
        long bloqueadas = taskRepository.countByEstado(EstadoTarea.BLOQUEADO);
        long proximas = taskRepository.countByEstadoNotAndFechaLimiteBetween(
                EstadoTarea.COMPLETADO, hoy, hoy.plusDays(7));
        return new TaskSummaryResponse(total, completadas, proximas, bloqueadas);
    }

    private Task findTask(UUID id) {
        return taskRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Tarea", id));
    }
}

package com.laborar.okrs.web;

import com.laborar.okrs.dto.CreateTaskRequest;
import com.laborar.okrs.dto.PageResponse;
import com.laborar.okrs.dto.TaskResponse;
import com.laborar.okrs.dto.TaskSummaryResponse;
import com.laborar.okrs.dto.UpdateTaskRequest;
import com.laborar.okrs.model.enums.EstadoTarea;
import com.laborar.okrs.security.CurrentUser;
import com.laborar.okrs.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Endpoints de tareas. Capa: web (presentación).
 * El asesor queda acotado a sus tareas asignadas; crear/editar: asesor (propias) o supervisor.
 */
@RestController
@RequestMapping("/api/v1/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    /** GET /api/v1/tasks?assignee=&objective=&estado=&page=&size= — el asesor solo las suyas. */
    @GetMapping
    @PreAuthorize("hasAnyRole('ASESOR','SUPERVISOR','RRHH','DIRECCION')")
    public PageResponse<TaskResponse> listar(
            @RequestParam(name = "assignee", required = false) UUID assigneeId,
            @RequestParam(name = "objective", required = false) UUID objectiveId,
            @RequestParam(name = "estado", required = false) EstadoTarea estado,
            Pageable pageable) {
        UUID scopedAssignee = CurrentUser.isAsesor() ? CurrentUser.requireEmployeeId() : assigneeId;
        return taskService.listar(scopedAssignee, objectiveId, estado, pageable);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ASESOR','SUPERVISOR')")
    public TaskResponse crear(@Valid @RequestBody CreateTaskRequest request) {
        return taskService.crear(request);
    }

    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('ASESOR','SUPERVISOR','RRHH','DIRECCION')")
    public TaskSummaryResponse resumen() {
        return taskService.resumen();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ASESOR','SUPERVISOR','RRHH','DIRECCION')")
    public TaskResponse getById(@PathVariable UUID id) {
        TaskResponse response = taskService.getById(id);
        CurrentUser.assertOwnEmployeeIfAsesor(response.assigneeId());   // 🟦 el asesor solo sus tareas
        return response;
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('ASESOR','SUPERVISOR')")
    public TaskResponse actualizar(@PathVariable UUID id, @Valid @RequestBody UpdateTaskRequest request) {
        return taskService.actualizar(id, request);
    }
}

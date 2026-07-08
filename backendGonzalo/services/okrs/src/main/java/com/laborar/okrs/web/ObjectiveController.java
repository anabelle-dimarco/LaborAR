package com.laborar.okrs.web;

import com.laborar.okrs.dto.CheckInItemResponse;
import com.laborar.okrs.dto.CreateKeyResultRequest;
import com.laborar.okrs.dto.CreateObjectiveRequest;
import com.laborar.okrs.dto.KeyResultResponse;
import com.laborar.okrs.dto.ObjectiveResponse;
import com.laborar.okrs.dto.PageResponse;
import com.laborar.okrs.dto.UpdateObjectiveRequest;
import com.laborar.okrs.security.CurrentUser;
import com.laborar.okrs.service.CheckInService;
import com.laborar.okrs.service.ObjectiveService;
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

import java.util.List;
import java.util.UUID;

/**
 * Endpoints de objetivos, key results e historial de check-ins. Capa: web (presentación).
 * Crear/editar objetivos: supervisor/dirección. El asesor solo ve los objetivos de los que es owner.
 * ({@code ownerId} en el body es una asignación del supervisor/dirección, no la identidad del actor.)
 */
@RestController
@RequestMapping("/api/v1/objectives")
public class ObjectiveController {

    private final ObjectiveService objectiveService;
    private final CheckInService checkInService;

    public ObjectiveController(ObjectiveService objectiveService, CheckInService checkInService) {
        this.objectiveService = objectiveService;
        this.checkInService = checkInService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPERVISOR','DIRECCION')")
    public ObjectiveResponse crear(@Valid @RequestBody CreateObjectiveRequest request) {
        return objectiveService.crear(request);
    }

    /** GET /api/v1/objectives?period=&owner=&page=&size= — el asesor queda acotado a lo suyo. */
    @GetMapping
    @PreAuthorize("hasAnyRole('ASESOR','SUPERVISOR','RRHH','DIRECCION')")
    public PageResponse<ObjectiveResponse> listar(
            @RequestParam(name = "period", required = false) UUID periodId,
            @RequestParam(name = "owner", required = false) UUID ownerId,
            Pageable pageable) {
        UUID scopedOwner = CurrentUser.isAsesor() ? CurrentUser.requireEmployeeId() : ownerId;
        return objectiveService.listar(periodId, scopedOwner, pageable);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ASESOR','SUPERVISOR','RRHH','DIRECCION')")
    public ObjectiveResponse getById(@PathVariable UUID id) {
        ObjectiveResponse response = objectiveService.getById(id);
        CurrentUser.assertOwnEmployeeIfAsesor(response.ownerId());   // 🟦 el asesor solo sus objetivos
        return response;
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPERVISOR','DIRECCION')")
    public ObjectiveResponse actualizar(@PathVariable UUID id,
                                        @Valid @RequestBody UpdateObjectiveRequest request) {
        return objectiveService.actualizar(id, request);
    }

    @PostMapping("/{id}/key-results")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPERVISOR','DIRECCION')")
    public KeyResultResponse agregarKeyResult(@PathVariable UUID id,
                                              @Valid @RequestBody CreateKeyResultRequest request) {
        return objectiveService.agregarKeyResult(id, request);
    }

    @GetMapping("/{id}/key-results")
    @PreAuthorize("hasAnyRole('ASESOR','SUPERVISOR','RRHH','DIRECCION')")
    public List<KeyResultResponse> listarKeyResults(@PathVariable UUID id) {
        return objectiveService.listarKeyResults(id);
    }

    /** Historial de avances del objetivo (tendencia). */
    @GetMapping("/{id}/check-ins")
    @PreAuthorize("hasAnyRole('ASESOR','SUPERVISOR','RRHH','DIRECCION')")
    public List<CheckInItemResponse> historial(@PathVariable UUID id) {
        return checkInService.historialObjetivo(id);
    }
}

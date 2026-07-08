package com.laborar.okrs.web;

import com.laborar.okrs.dto.CheckInResponse;
import com.laborar.okrs.dto.CreateCheckInRequest;
import com.laborar.okrs.dto.PageResponse;
import com.laborar.okrs.security.CurrentUser;
import com.laborar.okrs.service.CheckInService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/** Endpoints de check-ins. Capa: web (presentación). El autor sale del JWT. */
@RestController
@RequestMapping("/api/v1/check-ins")
public class CheckInController {

    private final CheckInService checkInService;

    public CheckInController(CheckInService checkInService) {
        this.checkInService = checkInService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ASESOR','SUPERVISOR')")
    public CheckInResponse crear(@Valid @RequestBody CreateCheckInRequest request) {
        return checkInService.crear(CurrentUser.requireEmployeeId(), request);
    }

    /** GET /api/v1/check-ins — mis check-ins (autor del token). */
    @GetMapping
    @PreAuthorize("hasAnyRole('ASESOR','SUPERVISOR')")
    public PageResponse<CheckInResponse> listar(Pageable pageable) {
        return checkInService.listarPorAutor(CurrentUser.requireEmployeeId(), pageable);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ASESOR','SUPERVISOR','RRHH','DIRECCION')")
    public CheckInResponse getById(@PathVariable UUID id) {
        return checkInService.getById(id);
    }
}

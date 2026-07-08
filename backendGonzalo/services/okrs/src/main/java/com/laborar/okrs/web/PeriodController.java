package com.laborar.okrs.web;

import com.laborar.okrs.dto.CreatePeriodRequest;
import com.laborar.okrs.dto.PeriodResponse;
import com.laborar.okrs.service.PeriodService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Endpoints de períodos. Capa: web (presentación). */
@RestController
@RequestMapping("/api/v1/periods")
public class PeriodController {

    private final PeriodService periodService;

    public PeriodController(PeriodService periodService) {
        this.periodService = periodService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('RRHH','DIRECCION')")
    public PeriodResponse crear(@Valid @RequestBody CreatePeriodRequest request) {
        return periodService.crear(request);
    }

    @GetMapping
    public List<PeriodResponse> listar() {
        return periodService.listarActivos();
    }
}

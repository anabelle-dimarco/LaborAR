package com.laborar.permissions.web;

import com.laborar.permissions.dto.CreateLeaveBalanceRequest;
import com.laborar.permissions.dto.LeaveBalanceResponse;
import com.laborar.permissions.security.CurrentUser;
import com.laborar.permissions.service.LeaveBalanceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Endpoints del banco de días de permiso (§3.5). Capa: web (presentación).
 */
@RestController
@RequestMapping("/api/v1/permissions")
public class LeaveBalanceController {

    private final LeaveBalanceService balanceService;

    public LeaveBalanceController(LeaveBalanceService balanceService) {
        this.balanceService = balanceService;
    }

    /** POST /api/v1/permissions/balances — RRHH carga el banco de días de un empleado para un año. */
    @PostMapping("/balances")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('RRHH')")
    public LeaveBalanceResponse crear(@Valid @RequestBody CreateLeaveBalanceRequest request) {
        return balanceService.crear(request);
    }

    /** GET /api/v1/permissions/employee/{id}/balance?anio= — el asesor solo el suyo. */
    @GetMapping("/employee/{employeeId}/balance")
    @PreAuthorize("hasAnyRole('ASESOR','SUPERVISOR','RRHH')")
    public LeaveBalanceResponse getBalance(@PathVariable UUID employeeId, @RequestParam int anio) {
        CurrentUser.assertOwnEmployeeIfAsesor(employeeId);
        return balanceService.getByEmployeeAndYear(employeeId, anio);
    }
}

package com.laborar.permissions.service;

import com.laborar.permissions.dto.CreateLeaveBalanceRequest;
import com.laborar.permissions.dto.LeaveBalanceResponse;

import java.util.UUID;

/** Casos de uso del banco de días. Capa: service (aplicación / negocio). */
public interface LeaveBalanceService {

    LeaveBalanceResponse crear(CreateLeaveBalanceRequest request);

    LeaveBalanceResponse getByEmployeeAndYear(UUID employeeId, int anio);
}

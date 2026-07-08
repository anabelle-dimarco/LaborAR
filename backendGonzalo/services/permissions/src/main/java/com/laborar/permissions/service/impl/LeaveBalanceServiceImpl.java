package com.laborar.permissions.service.impl;

import com.laborar.permissions.dto.CreateLeaveBalanceRequest;
import com.laborar.permissions.dto.LeaveBalanceResponse;
import com.laborar.permissions.exception.BusinessException;
import com.laborar.permissions.exception.ResourceNotFoundException;
import com.laborar.permissions.mapper.PermissionMapper;
import com.laborar.permissions.model.LeaveBalance;
import com.laborar.permissions.repository.LeaveBalanceRepository;
import com.laborar.permissions.service.LeaveBalanceService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/** Implementación del banco de días. Capa: service (aplicación / negocio). */
@Service
public class LeaveBalanceServiceImpl implements LeaveBalanceService {

    private final LeaveBalanceRepository balanceRepository;
    private final PermissionMapper mapper;

    public LeaveBalanceServiceImpl(LeaveBalanceRepository balanceRepository, PermissionMapper mapper) {
        this.balanceRepository = balanceRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public LeaveBalanceResponse crear(CreateLeaveBalanceRequest request) {
        if (balanceRepository.existsByEmployeeIdAndAnio(request.employeeId(), request.anio())) {
            throw new BusinessException("Ya existe un banco de días para ese empleado en %d"
                    .formatted(request.anio()));
        }
        LeaveBalance balance = new LeaveBalance();
        balance.setEmployeeId(request.employeeId());
        balance.setAnio(request.anio());
        balance.setDiasTotalAnual(request.diasTotalAnual());
        balance.setDiasConsumidos(0);
        return mapper.toBalanceResponse(balanceRepository.save(balance));
    }

    @Override
    @Transactional(readOnly = true)
    public LeaveBalanceResponse getByEmployeeAndYear(UUID employeeId, int anio) {
        return mapper.toBalanceResponse(balanceRepository
                .findByEmployeeIdAndAnio(employeeId, anio)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Banco de días", "%s %d".formatted(employeeId, anio))));
    }
}

package com.laborar.okrs.service.impl;

import com.laborar.okrs.dto.CreatePeriodRequest;
import com.laborar.okrs.dto.PeriodResponse;
import com.laborar.okrs.mapper.OkrsMapper;
import com.laborar.okrs.model.Period;
import com.laborar.okrs.repository.PeriodRepository;
import com.laborar.okrs.service.PeriodService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Implementación de períodos. Capa: service (aplicación / negocio). */
@Service
public class PeriodServiceImpl implements PeriodService {

    private final PeriodRepository periodRepository;
    private final OkrsMapper mapper;

    public PeriodServiceImpl(PeriodRepository periodRepository, OkrsMapper mapper) {
        this.periodRepository = periodRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public PeriodResponse crear(CreatePeriodRequest request) {
        Period p = new Period();
        p.setNombre(request.nombre());
        p.setCiclo(request.ciclo());
        p.setFechaInicio(request.fechaInicio());
        p.setFechaFin(request.fechaFin());
        p.setActivo(true);
        return mapper.toPeriodResponse(periodRepository.save(p));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PeriodResponse> listarActivos() {
        return periodRepository.findByActivoTrueOrderByFechaInicioDesc().stream()
                .map(mapper::toPeriodResponse)
                .toList();
    }
}

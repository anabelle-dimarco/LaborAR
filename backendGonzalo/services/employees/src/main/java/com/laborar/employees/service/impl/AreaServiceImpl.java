package com.laborar.employees.service.impl;

import com.laborar.employees.dto.AreaResponse;
import com.laborar.employees.dto.OrgChartNodeResponse;
import com.laborar.employees.mapper.AreaMapper;
import com.laborar.employees.model.Area;
import com.laborar.employees.repository.AreaRepository;
import com.laborar.employees.service.AreaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Implementación de los casos de uso de áreas y organigrama.
 * Capa: service (aplicación / negocio).
 */
@Service
public class AreaServiceImpl implements AreaService {

    private final AreaRepository areaRepository;
    private final AreaMapper areaMapper;

    public AreaServiceImpl(AreaRepository areaRepository, AreaMapper areaMapper) {
        this.areaRepository = areaRepository;
        this.areaMapper = areaMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AreaResponse> findAll() {
        return areaRepository.findAll().stream()
                .map(areaMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrgChartNodeResponse> getOrgChart() {
        // Se cargan todas las áreas una vez y se arma el árbol en memoria (evita N+1).
        List<Area> todas = areaRepository.findAll();
        Map<Object, List<Area>> hijosPorPadre = todas.stream()
                .filter(a -> a.getParent() != null)
                .collect(Collectors.groupingBy(a -> a.getParent().getId()));

        return todas.stream()
                .filter(a -> a.getParent() == null)
                .map(raiz -> toNode(raiz, hijosPorPadre))
                .toList();
    }

    private OrgChartNodeResponse toNode(Area area, Map<Object, List<Area>> hijosPorPadre) {
        List<OrgChartNodeResponse> hijos = hijosPorPadre
                .getOrDefault(area.getId(), List.of()).stream()
                .map(h -> toNode(h, hijosPorPadre))
                .toList();

        return new OrgChartNodeResponse(
                area.getId(),
                area.getNombre(),
                area.getNivel(),
                area.getDescripcion(),
                area.getLiderEmpleadoId(),
                hijos
        );
    }
}

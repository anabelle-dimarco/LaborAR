package com.laborar.employees.mapper;

import com.laborar.employees.dto.AreaResponse;
import com.laborar.employees.model.Area;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Conversión Area → DTO de salida.
 * Capa: mapper (conversión).
 */
@Mapper(componentModel = "spring")
public interface AreaMapper {

    @Mapping(target = "parentId", source = "parent.id")
    AreaResponse toResponse(Area area);
}

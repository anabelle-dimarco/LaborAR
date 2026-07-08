package com.laborar.attendance.mapper;

import com.laborar.attendance.dto.WorkScheduleDayResponse;
import com.laborar.attendance.dto.WorkScheduleResponse;
import com.laborar.attendance.model.WorkSchedule;
import com.laborar.attendance.model.WorkScheduleDay;
import org.mapstruct.Mapper;

/**
 * Conversión WorkSchedule/WorkScheduleDay → DTOs de salida.
 * Capa: mapper (conversión).
 */
@Mapper(componentModel = "spring")
public interface WorkScheduleMapper {

    WorkScheduleResponse toResponse(WorkSchedule workSchedule);

    WorkScheduleDayResponse toDayResponse(WorkScheduleDay day);
}

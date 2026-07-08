package com.laborar.okrs.mapper;

import com.laborar.okrs.dto.CalendarEventResponse;
import com.laborar.okrs.dto.CheckInItemResponse;
import com.laborar.okrs.dto.CheckInResponse;
import com.laborar.okrs.dto.KeyResultResponse;
import com.laborar.okrs.dto.ObjectiveResponse;
import com.laborar.okrs.dto.PeriodResponse;
import com.laborar.okrs.dto.TaskResponse;
import com.laborar.okrs.model.CalendarEvent;
import com.laborar.okrs.model.CheckIn;
import com.laborar.okrs.model.CheckInItem;
import com.laborar.okrs.model.KeyResult;
import com.laborar.okrs.model.Objective;
import com.laborar.okrs.model.Period;
import com.laborar.okrs.model.Task;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Conversión entidades → DTOs de salida del módulo OKRs. Capa: mapper (conversión).
 */
@Mapper(componentModel = "spring")
public interface OkrsMapper {

    PeriodResponse toPeriodResponse(Period period);

    @Mapping(target = "periodId", source = "period.id")
    @Mapping(target = "periodNombre", source = "period.nombre")
    ObjectiveResponse toObjectiveResponse(Objective objective);

    KeyResultResponse toKeyResultResponse(KeyResult keyResult);

    CheckInResponse toCheckInResponse(CheckIn checkIn);

    @Mapping(target = "objectiveId", source = "objective.id")
    @Mapping(target = "objectiveTitulo", source = "objective.titulo")
    CheckInItemResponse toCheckInItemResponse(CheckInItem item);

    @Mapping(target = "objectiveId", source = "objective.id")
    @Mapping(target = "objectiveTitulo", source = "objective.titulo")
    TaskResponse toTaskResponse(Task task);

    CalendarEventResponse toCalendarEventResponse(CalendarEvent event);
}

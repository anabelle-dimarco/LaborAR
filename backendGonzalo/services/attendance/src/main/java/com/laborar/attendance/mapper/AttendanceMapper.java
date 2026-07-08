package com.laborar.attendance.mapper;

import com.laborar.attendance.dto.AttendanceBreakResponse;
import com.laborar.attendance.dto.AttendanceRecordResponse;
import com.laborar.attendance.model.AttendanceBreak;
import com.laborar.attendance.model.AttendanceRecord;
import org.mapstruct.Mapper;

/**
 * Conversión AttendanceRecord/AttendanceBreak → DTOs de salida.
 * Capa: mapper (conversión).
 */
@Mapper(componentModel = "spring")
public interface AttendanceMapper {

    AttendanceRecordResponse toResponse(AttendanceRecord record);

    AttendanceBreakResponse toBreakResponse(AttendanceBreak attendanceBreak);
}

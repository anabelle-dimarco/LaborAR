package com.laborar.attendance.dto;

import com.laborar.attendance.model.enums.EstadoAsistencia;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

/**
 * Carga/corrección manual de asistencia por RRHH (fuente MANUAL_RRHH). Capa: dto (contrato).
 * Cubre "cargar salida manual", "registrar permiso extemporáneo" y "guardar y validar".
 */
public record ManualAttendanceRequest(
        @NotNull(message = "employeeId es obligatorio")
        UUID employeeId,

        @NotNull(message = "La fecha es obligatoria")
        LocalDate fecha,

        LocalTime horaEntrada,

        LocalTime horaSalida,

        /** Opcional: override del estado (p. ej. AUSENTE_JUST para registrar un permiso). */
        EstadoAsistencia estado,

        @NotBlank(message = "La justificación es obligatoria en la carga manual")
        String justificacion
) {
}

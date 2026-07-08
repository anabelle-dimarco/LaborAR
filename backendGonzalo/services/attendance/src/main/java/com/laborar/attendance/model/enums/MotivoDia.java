package com.laborar.attendance.model.enums;

/** Motivo/clasificación de un día dentro del horario mensual del empleado. */
public enum MotivoDia {
    NORMAL,    // día laborable estándar
    FERIADO,   // no laborable por feriado
    FRANCO,    // día de descanso
    LICENCIA   // no laborable por licencia
}

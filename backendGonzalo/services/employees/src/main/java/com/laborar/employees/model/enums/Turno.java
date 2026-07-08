package com.laborar.employees.model.enums;

/**
 * Turno de trabajo del empleado (dato de contrato).
 * Se usa como **plantilla** en MS-2 para precargar las horas del día en el WorkSchedule;
 * RRHH puede ajustarlas después (jornada flexible).
 */
public enum Turno {
    MANANA,
    TARDE,
    COMPLETA
}

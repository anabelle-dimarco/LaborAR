package com.laborar.attendance.model.enums;

/**
 * Estado del registro de asistencia de un día.
 * AUSENTE_JUST = ausencia justificada por permiso/licencia (antes "Permiso").
 */
public enum EstadoAsistencia {
    COMPLETO,      // entrada + salida registradas
    PRESENTE,      // fichó dentro de tolerancia (jornada en curso)
    TARDE,         // fichó entrada después de la hora pactada + tolerancia
    SIN_SALIDA,    // marcó entrada pero no salida
    AUSENTE,       // día laborable sin marcas ni justificación
    AUSENTE_JUST,  // ausencia justificada (permiso/licencia aprobado)
    SIN_MARCAR     // aún no fichó (día en curso, sin datos)
}

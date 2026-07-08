package com.laborar.permissions.model.enums;

/** Duración del permiso (la elige el front en el formulario). */
public enum DuracionPermiso {
    HORAS,          // una fecha + cantidad de horas
    DIA_COMPLETO,   // un día
    VARIOS_DIAS     // rango fechaDesde..fechaHasta
}

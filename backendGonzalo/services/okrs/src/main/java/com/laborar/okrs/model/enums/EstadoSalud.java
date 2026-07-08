package com.laborar.okrs.model.enums;

/**
 * Salud de un objetivo según su progreso.
 * Umbrales: &lt;50 = EN_RIESGO · 50–74 = PRECAUCION · ≥75 = SALUDABLE.
 */
public enum EstadoSalud {
    SALUDABLE,
    PRECAUCION,
    EN_RIESGO;

    public static EstadoSalud fromProgreso(int progreso) {
        if (progreso >= 75) return SALUDABLE;
        if (progreso >= 50) return PRECAUCION;
        return EN_RIESGO;
    }
}

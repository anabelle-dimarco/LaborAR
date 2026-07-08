package com.laborar.employees.model.enums;

/**
 * País de la sede del empleado, con su zona horaria (IANA) por defecto.
 * Funciona como el "maphash" País→FranjaHoraria (hardcodeado para LATAM).
 * MS-2 usa la zona horaria del empleado para comparar el fichaje (UTC) contra la hora pactada (local).
 */
public enum Pais {
    AR("America/Argentina/Buenos_Aires"),
    UY("America/Montevideo"),
    CL("America/Santiago"),
    PY("America/Asuncion"),
    BO("America/La_Paz"),
    PE("America/Lima"),
    EC("America/Guayaquil"),
    CO("America/Bogota"),
    VE("America/Caracas"),
    MX("America/Mexico_City"),
    BR("America/Sao_Paulo"),
    CR("America/Costa_Rica"),
    PA("America/Panama"),
    GT("America/Guatemala"),
    HN("America/Tegucigalpa"),
    SV("America/El_Salvador"),
    NI("America/Managua"),
    DO("America/Santo_Domingo"),
    PR("America/Puerto_Rico");

    private final String zonaHorariaDefault;

    Pais(String zonaHorariaDefault) {
        this.zonaHorariaDefault = zonaHorariaDefault;
    }

    public String getZonaHorariaDefault() {
        return zonaHorariaDefault;
    }
}

package com.laborar.permissions.util;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

/**
 * Utilidad de días hábiles (lun–vie) con {@code java.time}. Los feriados NO se consideran en el MVP
 * (la fuente de verdad de feriados es el calendario editable de MS-2, integración posterior).
 * Capa: util.
 */
public final class DiasHabiles {

    private DiasHabiles() {
    }

    public static boolean esHabil(LocalDate d) {
        DayOfWeek dow = d.getDayOfWeek();
        return dow != DayOfWeek.SATURDAY && dow != DayOfWeek.SUNDAY;
    }

    /** Días hábiles en el rango [desde, hasta] (inclusive). */
    public static List<LocalDate> entre(LocalDate desde, LocalDate hasta) {
        return desde.datesUntil(hasta.plusDays(1)).filter(DiasHabiles::esHabil).toList();
    }

    public static long contar(LocalDate desde, LocalDate hasta) {
        return desde.datesUntil(hasta.plusDays(1)).filter(DiasHabiles::esHabil).count();
    }
}

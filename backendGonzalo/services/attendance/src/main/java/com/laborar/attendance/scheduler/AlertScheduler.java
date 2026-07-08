package com.laborar.attendance.scheduler;

import com.laborar.attendance.service.AttendanceAlertService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneOffset;

/**
 * Ejecuta el cierre diario del motor de alertas sobre el día anterior.
 * Capa: scheduler (infraestructura). También se puede disparar a mano vía POST /alerts/run.
 */
@Component
public class AlertScheduler {

    private static final Logger log = LoggerFactory.getLogger(AlertScheduler.class);

    private final AttendanceAlertService alertService;

    public AlertScheduler(AttendanceAlertService alertService) {
        this.alertService = alertService;
    }

    /** Todos los días a las 03:30 UTC procesa las irregularidades del día anterior. */
    @Scheduled(cron = "0 30 3 * * *", zone = "UTC")
    public void cierreDiario() {
        LocalDate ayer = LocalDate.now(ZoneOffset.UTC).minusDays(1);
        int generadas = alertService.generarAlertas(ayer);
        log.info("Cierre diario de asistencia {}: {} alertas generadas", ayer, generadas);
    }
}

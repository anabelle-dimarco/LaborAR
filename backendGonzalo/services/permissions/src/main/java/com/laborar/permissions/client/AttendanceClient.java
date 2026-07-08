package com.laborar.permissions.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

/**
 * Cliente REST hacia MS-2 Asistencia. Capa: client (infraestructura).
 */
@Component
public class AttendanceClient {

    private static final Logger log = LoggerFactory.getLogger(AttendanceClient.class);

    private final RestClient client;

    public AttendanceClient(@Qualifier("attendanceRestClient") RestClient client) {
        this.client = client;
    }

    /**
     * Marca un día del calendario del empleado como LICENCIA (no laborable) en MS-2, al aprobar un
     * permiso día-based. Best-effort: si MS-2 no está o no hay horario de ese mes, no falla la aprobación.
     */
    public void marcarDiaLicencia(UUID employeeId, LocalDate fecha) {
        try {
            client.put()
                    .uri("/api/v1/schedules/employee/{id}/days/{fecha}", employeeId, fecha)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("esLaborable", false, "motivo", "LICENCIA"))
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            log.warn("No se pudo marcar el día {} como LICENCIA en MS-2 para {} ({}).",
                    fecha, employeeId, e.getMessage());
        }
    }
}

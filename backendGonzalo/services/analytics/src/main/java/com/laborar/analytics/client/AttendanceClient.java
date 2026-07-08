package com.laborar.analytics.client;

import com.laborar.analytics.client.dto.ExtAlert;
import com.laborar.analytics.client.dto.ExtAttendanceRecord;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Cliente REST hacia MS-2 Asistencia. Capa: client (infraestructura). */
@Component
public class AttendanceClient {

    private final RestClient client;

    public AttendanceClient(@Qualifier("attendanceRestClient") RestClient client) {
        this.client = client;
    }

    public List<ExtAttendanceRecord> records(LocalDate from, LocalDate to, UUID employeeId) {
        return client.get().uri(b -> {
            b.path("/api/v1/attendance/records").queryParam("from", from).queryParam("to", to);
            if (employeeId != null) b.queryParam("employeeId", employeeId);
            return b.build();
        }).retrieve().body(new ParameterizedTypeReference<List<ExtAttendanceRecord>>() {});
    }

    public List<ExtAlert> alerts(String tipo, String estado) {
        return client.get().uri(b -> {
            b.path("/api/v1/attendance/alerts");
            if (tipo != null) b.queryParam("tipo", tipo);
            if (estado != null) b.queryParam("estado", estado);
            return b.build();
        }).retrieve().body(new ParameterizedTypeReference<List<ExtAlert>>() {});
    }
}

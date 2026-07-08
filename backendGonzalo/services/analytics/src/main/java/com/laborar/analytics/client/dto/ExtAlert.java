package com.laborar.analytics.client.dto;

import java.time.LocalDate;
import java.util.UUID;

/** Alerta de irregularidad (subconjunto consumido de MS-2). */
public record ExtAlert(UUID employeeId, String tipo, String estado, LocalDate fecha) {
}

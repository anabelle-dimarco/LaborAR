package com.laborar.employees.dto;

import java.time.OffsetDateTime;
import java.util.Map;

/**
 * Envelope uniforme de error (alineado con §7.2 del blueprint: {@code {error:{code,message,details}}}).
 * Capa: dto (contrato).
 */
public record ApiError(
        String code,
        String message,
        Map<String, String> details,
        OffsetDateTime timestamp
) {
    public static ApiError of(String code, String message, Map<String, String> details) {
        return new ApiError(code, message, details, OffsetDateTime.now());
    }
}

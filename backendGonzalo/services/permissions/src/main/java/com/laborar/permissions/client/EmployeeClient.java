package com.laborar.permissions.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.UUID;

/**
 * Cliente REST hacia MS-1 Empleados. Capa: client (infraestructura).
 */
@Component
public class EmployeeClient {

    private static final Logger log = LoggerFactory.getLogger(EmployeeClient.class);

    private final RestClient client;

    public EmployeeClient(@Qualifier("employeesRestClient") RestClient client) {
        this.client = client;
    }

    /**
     * Verifica si el empleado existe en MS-1.
     * Si MS-1 no está disponible, no bloquea (best-effort → devuelve true y loguea).
     */
    public boolean existe(UUID employeeId) {
        try {
            client.get().uri("/api/v1/employees/{id}", employeeId).retrieve().toBodilessEntity();
            return true;
        } catch (HttpClientErrorException.NotFound e) {
            return false;
        } catch (Exception e) {
            log.warn("No se pudo validar el empleado {} contra MS-1 ({}). Se continúa.",
                    employeeId, e.getMessage());
            return true;
        }
    }
}

package com.laborar.employees;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

/**
 * Microservicio MS-1 Empleados.
 * Directorio de empleados, perfiles, áreas/organigrama y documentación.
 */
@SpringBootApplication
public class EmployeesApplication {

    public static void main(String[] args) {
        // El backend persiste en UTC. Además evita que el driver de Postgres propague un alias de
        // zona horaria obsoleto del SO (p. ej. "America/Buenos_Aires") que PostgreSQL 16 rechaza.
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        SpringApplication.run(EmployeesApplication.class, args);
    }
}

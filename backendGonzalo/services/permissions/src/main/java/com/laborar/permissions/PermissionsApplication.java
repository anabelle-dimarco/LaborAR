package com.laborar.permissions;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

/**
 * Microservicio MS-3 Permisos.
 * Solicitudes de permisos/ausencias, aprobación, saldo de días y recuperación de horas.
 */
@SpringBootApplication
public class PermissionsApplication {

    public static void main(String[] args) {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        SpringApplication.run(PermissionsApplication.class, args);
    }
}

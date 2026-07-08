package com.laborar.attendance;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.util.TimeZone;

/**
 * Microservicio MS-2 Asistencia + Horarios.
 * Fichaje (entrada/salida/breaks), turnos/horarios mensuales y detección de irregularidades.
 */
@EnableScheduling
@SpringBootApplication
public class AttendanceApplication {

    public static void main(String[] args) {
        // El backend persiste en UTC. La conversión a hora local se hace con la zona del empleado.
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        SpringApplication.run(AttendanceApplication.class, args);
    }
}

package com.laborar.okrs;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

/**
 * Microservicio MS-4 OKRs + Tareas.
 * Objetivos, key results, check-ins semanales, tareas y calendario.
 */
@SpringBootApplication
public class OkrsApplication {

    public static void main(String[] args) {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        SpringApplication.run(OkrsApplication.class, args);
    }
}

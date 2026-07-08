package com.laborar.analytics;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

/**
 * Microservicio MS-5 Analytics.
 * Reportes y KPIs consolidados; agregador REST que lee de MS-1 a MS-4 (sin base de datos propia).
 */
@SpringBootApplication
public class AnalyticsApplication {

    public static void main(String[] args) {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        SpringApplication.run(AnalyticsApplication.class, args);
    }
}

package com.laborar.permissions.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * URLs de los microservicios con los que se comunica MS-3 (prefijo {@code laborar.clients}).
 * Capa: config (transversal).
 */
@ConfigurationProperties(prefix = "laborar.clients")
public class ClientsProperties {

    private String employeesUrl = "http://localhost:8081";
    private String attendanceUrl = "http://localhost:8082";

    public String getEmployeesUrl() {
        return employeesUrl;
    }

    public void setEmployeesUrl(String employeesUrl) {
        this.employeesUrl = employeesUrl;
    }

    public String getAttendanceUrl() {
        return attendanceUrl;
    }

    public void setAttendanceUrl(String attendanceUrl) {
        this.attendanceUrl = attendanceUrl;
    }
}

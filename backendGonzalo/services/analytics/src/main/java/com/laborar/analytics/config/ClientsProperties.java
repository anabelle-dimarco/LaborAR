package com.laborar.analytics.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** URLs de los MS de origen ({@code laborar.clients}). Capa: config (transversal). */
@ConfigurationProperties(prefix = "laborar.clients")
public class ClientsProperties {

    private String employeesUrl = "http://localhost:8081";
    private String attendanceUrl = "http://localhost:8082";
    private String permissionsUrl = "http://localhost:8083";
    private String okrsUrl = "http://localhost:8084";

    public String getEmployeesUrl() { return employeesUrl; }
    public void setEmployeesUrl(String v) { this.employeesUrl = v; }
    public String getAttendanceUrl() { return attendanceUrl; }
    public void setAttendanceUrl(String v) { this.attendanceUrl = v; }
    public String getPermissionsUrl() { return permissionsUrl; }
    public void setPermissionsUrl(String v) { this.permissionsUrl = v; }
    public String getOkrsUrl() { return okrsUrl; }
    public void setOkrsUrl(String v) { this.okrsUrl = v; }
}

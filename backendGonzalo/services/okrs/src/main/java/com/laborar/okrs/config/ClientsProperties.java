package com.laborar.okrs.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** URLs de los MS con los que se comunica MS-4 ({@code laborar.clients}). Capa: config (transversal). */
@ConfigurationProperties(prefix = "laborar.clients")
public class ClientsProperties {

    private String employeesUrl = "http://localhost:8081";

    public String getEmployeesUrl() {
        return employeesUrl;
    }

    public void setEmployeesUrl(String employeesUrl) {
        this.employeesUrl = employeesUrl;
    }
}

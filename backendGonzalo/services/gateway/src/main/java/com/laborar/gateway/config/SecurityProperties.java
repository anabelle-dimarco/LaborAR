package com.laborar.gateway.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * Configuración tipada del filtro de seguridad del gateway (prefijo {@code laborar.security}).
 * Capa: config (transversal).
 */
@ConfigurationProperties(prefix = "laborar.security")
public class SecurityProperties {

    /** Si está deshabilitado, el gateway solo enruta (útil hasta tener el identity service). */
    private boolean enabled = false;

    /** Rutas que no requieren JWT (login, health, etc.). */
    private List<String> publicPaths = List.of("/api/v1/auth/login", "/actuator/health");

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public List<String> getPublicPaths() {
        return publicPaths;
    }

    public void setPublicPaths(List<String> publicPaths) {
        this.publicPaths = publicPaths;
    }
}

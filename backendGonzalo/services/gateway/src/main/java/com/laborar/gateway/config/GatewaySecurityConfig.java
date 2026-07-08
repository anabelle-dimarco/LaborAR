package com.laborar.gateway.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

/**
 * Seguridad del gateway (WebFlux). Valida la firma del JWT en el borde (fail-fast) y deja pasar
 * el header {@code Authorization} aguas abajo, donde cada microservicio vuelve a validarlo y
 * aplica su RBAC (defensa en profundidad). Capa: config (transversal).
 *
 * <p>Se puede desactivar con {@code laborar.security.enabled=false} (modo solo-ruteo, para dev).
 */
@Configuration
public class GatewaySecurityConfig {

    private static final String[] PUBLIC_GET = {"/oauth2/jwks", "/actuator/health", "/actuator/info"};
    private static final String[] PUBLIC_POST = {"/api/v1/auth/login", "/api/v1/auth/refresh"};

    /** Cadena con validación de token activa (default). */
    @Bean
    @ConditionalOnProperty(name = "laborar.security.enabled", havingValue = "true", matchIfMissing = true)
    public SecurityWebFilterChain securedChain(ServerHttpSecurity http) {
        http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(ex -> ex
                        .pathMatchers(HttpMethod.GET, PUBLIC_GET).permitAll()
                        .pathMatchers(HttpMethod.POST, PUBLIC_POST).permitAll()
                        .pathMatchers(HttpMethod.OPTIONS).permitAll()
                        .anyExchange().authenticated())
                .oauth2ResourceServer(oauth -> oauth.jwt(jwt -> {
                }));
        return http.build();
    }

    /** Cadena sin autenticación (solo ruteo), cuando la seguridad se desactiva por config. */
    @Bean
    @ConditionalOnProperty(name = "laborar.security.enabled", havingValue = "false")
    public SecurityWebFilterChain openChain(ServerHttpSecurity http) {
        http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(ex -> ex.anyExchange().permitAll());
        return http.build();
    }
}

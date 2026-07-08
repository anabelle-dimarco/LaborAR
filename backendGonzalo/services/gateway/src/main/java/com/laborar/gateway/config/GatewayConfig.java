package com.laborar.gateway.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Habilita las propiedades de configuración del gateway.
 * Capa: config (transversal).
 */
@Configuration
@EnableConfigurationProperties(SecurityProperties.class)
public class GatewayConfig {
}

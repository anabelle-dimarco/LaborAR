package com.laborar.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada del API Gateway de LaborAR.
 *
 * <p>Responsabilidad del gateway:
 * <ul>
 *   <li>Enrutar las peticiones del front hacia el microservicio correspondiente (ver application.yml).</li>
 *   <li>Centralizar autenticación (validación de JWT) y CORS.</li>
 *   <li>Punto único para rate-limiting/observabilidad transversal.</li>
 * </ul>
 * El gateway NO contiene lógica de negocio.
 */
@SpringBootApplication
public class GatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }
}

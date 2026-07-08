package com.laborar.permissions.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

/**
 * Define los clientes REST hacia los otros microservicios (comunicación service-to-service).
 * Capa: config (transversal).
 */
@Configuration
@EnableConfigurationProperties(ClientsProperties.class)
public class RestClientConfig {

    private final TokenRelayInterceptor tokenRelay;

    public RestClientConfig(TokenRelayInterceptor tokenRelay) {
        this.tokenRelay = tokenRelay;
    }

    @Bean
    RestClient employeesRestClient(ClientsProperties props) {
        return RestClient.builder().baseUrl(props.getEmployeesUrl())
                .requestInterceptor(tokenRelay).build();
    }

    @Bean
    RestClient attendanceRestClient(ClientsProperties props) {
        return RestClient.builder().baseUrl(props.getAttendanceUrl())
                .requestInterceptor(tokenRelay).build();
    }
}

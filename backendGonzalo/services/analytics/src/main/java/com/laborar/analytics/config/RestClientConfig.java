package com.laborar.analytics.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

/** Clientes REST hacia los 4 microservicios de origen. Capa: config (transversal). */
@Configuration
@EnableConfigurationProperties(ClientsProperties.class)
public class RestClientConfig {

    private final TokenRelayInterceptor tokenRelay;

    public RestClientConfig(TokenRelayInterceptor tokenRelay) {
        this.tokenRelay = tokenRelay;
    }

    @Bean
    RestClient employeesRestClient(ClientsProperties p) {
        return RestClient.builder().baseUrl(p.getEmployeesUrl()).requestInterceptor(tokenRelay).build();
    }

    @Bean
    RestClient attendanceRestClient(ClientsProperties p) {
        return RestClient.builder().baseUrl(p.getAttendanceUrl()).requestInterceptor(tokenRelay).build();
    }

    @Bean
    RestClient permissionsRestClient(ClientsProperties p) {
        return RestClient.builder().baseUrl(p.getPermissionsUrl()).requestInterceptor(tokenRelay).build();
    }

    @Bean
    RestClient okrsRestClient(ClientsProperties p) {
        return RestClient.builder().baseUrl(p.getOkrsUrl()).requestInterceptor(tokenRelay).build();
    }
}

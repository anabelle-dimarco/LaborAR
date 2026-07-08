package com.laborar.okrs.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

/** Clientes REST hacia otros microservicios. Capa: config (transversal). */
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
}

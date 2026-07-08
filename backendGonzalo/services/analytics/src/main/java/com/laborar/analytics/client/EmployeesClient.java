package com.laborar.analytics.client;

import com.laborar.analytics.client.dto.ExtArea;
import com.laborar.analytics.client.dto.ExtEmployee;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

/** Cliente REST hacia MS-1 Empleados. Capa: client (infraestructura). */
@Component
public class EmployeesClient {

    private final RestClient client;

    public EmployeesClient(@Qualifier("employeesRestClient") RestClient client) {
        this.client = client;
    }

    public List<ExtEmployee> all() {
        return client.get().uri("/api/v1/employees/all").retrieve()
                .body(new ParameterizedTypeReference<List<ExtEmployee>>() {});
    }

    public List<ExtArea> areas() {
        return client.get().uri("/api/v1/areas").retrieve()
                .body(new ParameterizedTypeReference<List<ExtArea>>() {});
    }
}

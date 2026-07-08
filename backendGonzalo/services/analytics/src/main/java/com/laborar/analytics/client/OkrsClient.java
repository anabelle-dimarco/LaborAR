package com.laborar.analytics.client;

import com.laborar.analytics.client.dto.ExtObjective;
import com.laborar.analytics.client.dto.ExtPage;
import com.laborar.analytics.client.dto.ExtTaskSummary;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.UUID;

/** Cliente REST hacia MS-4 OKRs. Capa: client (infraestructura). */
@Component
public class OkrsClient {

    private final RestClient client;

    public OkrsClient(@Qualifier("okrsRestClient") RestClient client) {
        this.client = client;
    }

    public List<ExtObjective> objectives(UUID periodId) {
        ExtPage<ExtObjective> page = client.get().uri(b -> {
            b.path("/api/v1/objectives").queryParam("size", 10000);
            if (periodId != null) b.queryParam("period", periodId);
            return b.build();
        }).retrieve().body(new ParameterizedTypeReference<ExtPage<ExtObjective>>() {});
        return page != null ? page.content() : List.of();
    }

    public ExtTaskSummary taskSummary() {
        return client.get().uri("/api/v1/tasks/summary").retrieve().body(ExtTaskSummary.class);
    }
}

package com.laborar.analytics.client;

import com.laborar.analytics.client.dto.ExtPage;
import com.laborar.analytics.client.dto.ExtPermission;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

/** Cliente REST hacia MS-3 Permisos. Capa: client (infraestructura). */
@Component
public class PermissionsClient {

    private final RestClient client;

    public PermissionsClient(@Qualifier("permissionsRestClient") RestClient client) {
        this.client = client;
    }

    /** Todas las solicitudes (page grande → se agrega en MS-5). */
    public List<ExtPermission> all() {
        ExtPage<ExtPermission> page = client.get().uri("/api/v1/permissions?size=10000").retrieve()
                .body(new ParameterizedTypeReference<ExtPage<ExtPermission>>() {});
        return page != null ? page.content() : List.of();
    }
}

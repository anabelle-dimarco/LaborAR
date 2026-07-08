package com.laborar.identity.web;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Publica el JWKS (solo la clave pública) para que los demás microservicios validen los tokens.
 * Endpoint público. Capa: web (presentación).
 */
@RestController
public class JwksController {

    private final RSAKey rsaKey;

    public JwksController(RSAKey rsaKey) {
        this.rsaKey = rsaKey;
    }

    @GetMapping("/oauth2/jwks")
    public Map<String, Object> jwks() {
        // toPublicJWK() descarta la parte privada: solo se expone lo necesario para validar.
        return new JWKSet(rsaKey.toPublicJWK()).toJSONObject();
    }
}

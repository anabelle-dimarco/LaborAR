package com.laborar.identity.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.core.io.Resource;

/** Parámetros de emisión de JWT (bajo {@code laborar.jwt}). Capa: config (transversal). */
@Getter
@Setter
@ConfigurationProperties(prefix = "laborar.jwt")
public class JwtProperties {

    /** Emisor (claim {@code iss}). */
    private String issuer;

    /** Identificador de la clave (kid) publicado en el JWKS. */
    private String keyId;

    /** Clave privada RSA en PEM (PKCS#8) — firma los tokens. */
    private Resource privateKey;

    /** Clave pública RSA en PEM — valida y se publica vía JWKS. */
    private Resource publicKey;

    /** Vigencia del access token, en minutos. */
    private long accessTokenTtlMinutes = 60;

    /** Vigencia del refresh token, en días. */
    private long refreshTokenTtlDays = 7;
}

package com.laborar.identity.service;

import com.laborar.identity.config.JwtProperties;
import com.laborar.identity.model.User;
import org.springframework.security.oauth2.jose.jws.JwsAlgorithms;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

/**
 * Emite los JWT firmados en RS256. El access token lleva role + employeeId (los usa el RBAC de cada MS);
 * el refresh token solo sirve para renovar. Capa: service (aplicación).
 */
@Service
public class JwtService {

    /** Distingue access de refresh en el claim {@code typ}. */
    public static final String CLAIM_TOKEN_TYPE = "typ";
    public static final String TYPE_ACCESS = "access";
    public static final String TYPE_REFRESH = "refresh";

    private final JwtEncoder encoder;
    private final JwtProperties props;

    public JwtService(JwtEncoder encoder, JwtProperties props) {
        this.encoder = encoder;
        this.props = props;
    }

    public long getAccessTtlSeconds() {
        return Duration.ofMinutes(props.getAccessTokenTtlMinutes()).toSeconds();
    }

    /** Token de acceso: identidad + rol + empleado, vigencia corta. */
    public String issueAccessToken(User user) {
        Instant now = Instant.now();
        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .issuer(props.getIssuer())
                .issuedAt(now)
                .expiresAt(now.plus(Duration.ofMinutes(props.getAccessTokenTtlMinutes())))
                .subject(user.getId().toString())
                .claim("email", user.getEmail())
                .claim("role", user.getRole().name())
                .claim(CLAIM_TOKEN_TYPE, TYPE_ACCESS);
        if (user.getEmployeeId() != null) {
            claims.claim("employeeId", user.getEmployeeId().toString());
        }
        return encode(claims.build());
    }

    /** Token de refresco: mínimo indispensable, vigencia larga. */
    public String issueRefreshToken(User user) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(props.getIssuer())
                .issuedAt(now)
                .expiresAt(now.plus(Duration.ofDays(props.getRefreshTokenTtlDays())))
                .subject(user.getId().toString())
                .claim(CLAIM_TOKEN_TYPE, TYPE_REFRESH)
                .build();
        return encode(claims);
    }

    private String encode(JwtClaimsSet claims) {
        JwsHeader header = JwsHeader.with(() -> JwsAlgorithms.RS256)
                .keyId(props.getKeyId())
                .build();
        Jwt jwt = encoder.encode(JwtEncoderParameters.from(header, claims));
        return jwt.getTokenValue();
    }
}

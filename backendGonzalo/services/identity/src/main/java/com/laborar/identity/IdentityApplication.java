package com.laborar.identity;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

/**
 * Microservicio Identity / Auth.
 * Gestión de usuarios, login con JWT firmado en RS256, publicación de JWKS y roles (RBAC).
 */
@SpringBootApplication
public class IdentityApplication {

    public static void main(String[] args) {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        SpringApplication.run(IdentityApplication.class, args);
    }
}

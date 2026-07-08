package com.laborar.identity.exception;

/** Credenciales inválidas o token no válido (→ 401). Capa: exception (transversal). */
public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String message) {
        super(message);
    }
}

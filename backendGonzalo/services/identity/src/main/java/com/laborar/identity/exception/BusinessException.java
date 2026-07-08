package com.laborar.identity.exception;

/** Violación de una regla de negocio (→ 409). Capa: exception (transversal). */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}

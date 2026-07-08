package com.laborar.permissions.exception;

/** Violación de regla de negocio → HTTP 409. Capa: exception (transversal). */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}

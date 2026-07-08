package com.laborar.employees.exception;

/**
 * Violación de una regla de negocio (p. ej. legajo/email duplicado). Se traduce a HTTP 409.
 * Capa: exception (transversal).
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}

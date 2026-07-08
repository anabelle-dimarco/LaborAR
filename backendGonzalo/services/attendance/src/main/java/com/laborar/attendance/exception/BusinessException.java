package com.laborar.attendance.exception;

/**
 * Violación de una regla de negocio (p. ej. doble fichaje de entrada). Se traduce a HTTP 409.
 * Capa: exception (transversal).
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}

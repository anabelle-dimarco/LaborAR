package com.laborar.attendance.exception;

/**
 * Se lanza cuando un recurso solicitado no existe. Se traduce a HTTP 404.
 * Capa: exception (transversal).
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String recurso, Object id) {
        super("%s no encontrado: %s".formatted(recurso, id));
    }
}

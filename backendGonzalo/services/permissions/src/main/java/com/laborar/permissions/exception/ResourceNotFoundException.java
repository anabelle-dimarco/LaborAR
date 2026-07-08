package com.laborar.permissions.exception;

/** Recurso inexistente → HTTP 404. Capa: exception (transversal). */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String recurso, Object id) {
        super("%s no encontrado: %s".formatted(recurso, id));
    }
}

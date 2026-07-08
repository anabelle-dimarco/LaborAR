package com.laborar.employees.exception;

/**
 * Error al guardar/leer/borrar un archivo en el almacenamiento. Se traduce a HTTP 500.
 * Capa: exception (transversal).
 */
public class StorageException extends RuntimeException {

    public StorageException(String message, Throwable cause) {
        super(message, cause);
    }
}

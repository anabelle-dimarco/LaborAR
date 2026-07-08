package com.laborar.employees.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuración tipada del almacenamiento de archivos (prefijo {@code laborar.storage}).
 * Capa: config (transversal).
 */
@ConfigurationProperties(prefix = "laborar.storage")
public class StorageProperties {

    /** Carpeta raíz donde se guardan los documentos. */
    private String basePath = "./storage/documents";

    public String getBasePath() {
        return basePath;
    }

    public void setBasePath(String basePath) {
        this.basePath = basePath;
    }
}

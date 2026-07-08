package com.laborar.employees.service;

import com.laborar.employees.dto.DocumentResponse;
import com.laborar.employees.model.enums.FormatoDocumento;
import com.laborar.employees.model.enums.TipoDocumento;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

/**
 * Casos de uso de la documentación del empleado.
 * Capa: service (aplicación / negocio).
 */
public interface DocumentService {

    List<DocumentResponse> listByEmployee(UUID employeeId);

    DocumentResponse upload(UUID employeeId, TipoDocumento tipo, MultipartFile file);

    void delete(UUID employeeId, UUID documentId);

    DownloadedFile download(UUID employeeId, UUID documentId);

    /** Resultado de una descarga: el contenido + metadatos para construir la respuesta HTTP. */
    record DownloadedFile(Resource resource, String filename, FormatoDocumento formato) {
    }
}

package com.laborar.employees.web;

import com.laborar.employees.dto.DocumentResponse;
import com.laborar.employees.model.enums.TipoDocumento;
import com.laborar.employees.security.CurrentUser;
import com.laborar.employees.service.DocumentService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

/**
 * Endpoints REST de documentos del empleado (§3.2 del blueprint).
 * Capa: web (presentación).
 */
@RestController
@RequestMapping("/api/v1/employees/{employeeId}/documents")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ASESOR','RRHH')")
    public List<DocumentResponse> list(@PathVariable UUID employeeId) {
        CurrentUser.assertOwnEmployeeIfAsesor(employeeId);   // 🟦 el asesor solo sus documentos
        return documentService.listByEmployee(employeeId);
    }

    /** POST multipart/form-data con los campos: {@code tipo} (enum) y {@code file} (binario). */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ASESOR','RRHH')")
    public DocumentResponse upload(@PathVariable UUID employeeId,
                                   @RequestParam("tipo") TipoDocumento tipo,
                                   @RequestParam("file") MultipartFile file) {
        CurrentUser.assertOwnEmployeeIfAsesor(employeeId);
        return documentService.upload(employeeId, tipo, file);
    }

    @GetMapping("/{documentId}/download")
    @PreAuthorize("hasAnyRole('ASESOR','RRHH')")
    public ResponseEntity<Resource> download(@PathVariable UUID employeeId,
                                             @PathVariable UUID documentId) {
        CurrentUser.assertOwnEmployeeIfAsesor(employeeId);
        DocumentService.DownloadedFile file = documentService.download(employeeId, documentId);
        MediaType contentType = switch (file.formato()) {
            case PDF -> MediaType.APPLICATION_PDF;
            case JPG -> MediaType.IMAGE_JPEG;
            case PNG -> MediaType.IMAGE_PNG;
        };
        return ResponseEntity.ok()
                .contentType(contentType)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + file.filename() + "\"")
                .body(file.resource());
    }

    @DeleteMapping("/{documentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('RRHH')")
    public void delete(@PathVariable UUID employeeId, @PathVariable UUID documentId) {
        documentService.delete(employeeId, documentId);
    }
}

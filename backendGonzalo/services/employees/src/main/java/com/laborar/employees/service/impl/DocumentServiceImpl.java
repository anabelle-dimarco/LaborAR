package com.laborar.employees.service.impl;

import com.laborar.employees.dto.DocumentResponse;
import com.laborar.employees.exception.BusinessException;
import com.laborar.employees.exception.ResourceNotFoundException;
import com.laborar.employees.model.Document;
import com.laborar.employees.model.Employee;
import com.laborar.employees.model.enums.FormatoDocumento;
import com.laborar.employees.model.enums.TipoDocumento;
import com.laborar.employees.repository.DocumentRepository;
import com.laborar.employees.repository.EmployeeRepository;
import com.laborar.employees.service.DocumentService;
import com.laborar.employees.storage.FileStorageService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Implementación de los casos de uso de documentos: validación de formato, persistencia de metadatos
 * y delegación del binario al {@link FileStorageService}.
 * Capa: service (aplicación / negocio).
 */
@Service
public class DocumentServiceImpl implements DocumentService {

    private final DocumentRepository documentRepository;
    private final EmployeeRepository employeeRepository;
    private final FileStorageService fileStorageService;

    public DocumentServiceImpl(DocumentRepository documentRepository,
                               EmployeeRepository employeeRepository,
                               FileStorageService fileStorageService) {
        this.documentRepository = documentRepository;
        this.employeeRepository = employeeRepository;
        this.fileStorageService = fileStorageService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentResponse> listByEmployee(UUID employeeId) {
        requireEmployee(employeeId);
        return documentRepository.findByEmployeeId(employeeId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public DocumentResponse upload(UUID employeeId, TipoDocumento tipo, MultipartFile file) {
        Employee employee = requireEmployee(employeeId);
        FormatoDocumento formato = detectFormato(file.getOriginalFilename());

        String storageKey = fileStorageService.store(employeeId, file);

        Document document = new Document();
        document.setEmployee(employee);
        document.setTipo(tipo);
        document.setNombreArchivo(file.getOriginalFilename());
        document.setFormato(formato);
        document.setUrl(storageKey);                 // se guarda la clave de almacenamiento
        document.setFechaCarga(OffsetDateTime.now());

        return toResponse(documentRepository.save(document));
    }

    @Override
    @Transactional
    public void delete(UUID employeeId, UUID documentId) {
        Document document = requireDocument(employeeId, documentId);
        documentRepository.delete(document);
        fileStorageService.delete(document.getUrl());
    }

    @Override
    @Transactional(readOnly = true)
    public DownloadedFile download(UUID employeeId, UUID documentId) {
        Document document = requireDocument(employeeId, documentId);
        return new DownloadedFile(
                fileStorageService.loadAsResource(document.getUrl()),
                document.getNombreArchivo(),
                document.getFormato());
    }

    // ---------- helpers ----------

    private Employee requireEmployee(UUID employeeId) {
        return employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Empleado", employeeId));
    }

    private Document requireDocument(UUID employeeId, UUID documentId) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Documento", documentId));
        // Ownership: el documento debe pertenecer al empleado de la ruta.
        if (!document.getEmployee().getId().equals(employeeId)) {
            throw new ResourceNotFoundException("Documento", documentId);
        }
        return document;
    }

    private FormatoDocumento detectFormato(String filename) {
        String ext = StringUtils.getFilenameExtension(filename);
        if (ext == null) {
            throw new BusinessException("El archivo no tiene extensión");
        }
        return switch (ext.toLowerCase()) {
            case "pdf" -> FormatoDocumento.PDF;
            case "jpg", "jpeg" -> FormatoDocumento.JPG;
            case "png" -> FormatoDocumento.PNG;
            default -> throw new BusinessException(
                    "Formato no permitido: " + ext + " (solo PDF, JPG, PNG)");
        };
    }

    private DocumentResponse toResponse(Document d) {
        String downloadUrl = "/api/v1/employees/%s/documents/%s/download"
                .formatted(d.getEmployee().getId(), d.getId());
        return new DocumentResponse(
                d.getId(),
                d.getEmployee().getId(),
                d.getTipo(),
                d.getNombreArchivo(),
                d.getFormato(),
                downloadUrl,
                d.getFechaCarga());
    }
}

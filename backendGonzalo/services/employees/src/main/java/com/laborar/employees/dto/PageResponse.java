package com.laborar.employees.dto;

import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Envoltorio de paginación uniforme para todos los listados.
 * Capa: dto (contrato).
 */
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }
}

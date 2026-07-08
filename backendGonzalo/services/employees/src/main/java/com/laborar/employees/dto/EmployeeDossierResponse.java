package com.laborar.employees.dto;

import java.util.List;

/**
 * DTO de salida del "Expediente Completo" del empleado (datos propios del MS-1).
 * Las secciones de asistencia/permisos/OKRs se agregan a futuro consumiendo MS-2/3/4.
 * Capa: dto (contrato).
 */
public record EmployeeDossierResponse(
        EmployeeResponse empleado,
        List<DocumentResponse> documentos
) {
}

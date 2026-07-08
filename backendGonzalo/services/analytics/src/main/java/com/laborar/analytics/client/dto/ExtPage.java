package com.laborar.analytics.client.dto;

import java.util.List;

/** Página genérica tal como la devuelven los MS (solo los campos que consumimos). */
public record ExtPage<T>(List<T> content, long totalElements) {
}

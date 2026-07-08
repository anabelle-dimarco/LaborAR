package com.laborar.analytics.client.dto;

/** Resumen de tareas (de MS-4 /tasks/summary). */
public record ExtTaskSummary(long total, long completadas, long proximasAVencer, long bloqueadas) {
}

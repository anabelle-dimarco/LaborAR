-- =====================================================================
-- MS-3 Permisos — historial de recuperación de horas
-- Cada fila = un evento: qué día y cuántas horas recuperó el empleado.
-- =====================================================================

CREATE TABLE recuperacion_horas (
    id                    UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    permission_request_id UUID    NOT NULL REFERENCES permission_request (id) ON DELETE CASCADE,
    fecha                 DATE    NOT NULL,
    horas                 INTEGER NOT NULL,
    registrado_por_id     UUID,
    created_at            TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at            TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_rh_permission ON recuperacion_horas (permission_request_id);

-- =====================================================================
-- MS-3 Permisos — esquema inicial
-- employee_id / aprobador_id / adjunto_document_id son refs lógicas a otros MS (sin FK física).
-- =====================================================================

-- ---------- Catálogo de tipos (parametrizable) ----------
CREATE TABLE permission_type (
    id               UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nombre           VARCHAR(80) NOT NULL UNIQUE,
    consume_dias     BOOLEAN NOT NULL DEFAULT false,
    recuperable      BOOLEAN NOT NULL DEFAULT false,
    requiere_adjunto BOOLEAN NOT NULL DEFAULT false,
    auto_aprobable   BOOLEAN NOT NULL DEFAULT false,
    activo           BOOLEAN NOT NULL DEFAULT true
);

-- ---------- Banco de días de permiso ----------
CREATE TABLE leave_balance (
    id               UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id      UUID    NOT NULL,
    anio             INTEGER NOT NULL,
    dias_total_anual INTEGER NOT NULL,
    dias_consumidos  INTEGER NOT NULL DEFAULT 0,
    created_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (employee_id, anio)
);

-- ---------- Solicitudes ----------
CREATE TABLE permission_request (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id         UUID        NOT NULL,
    tipo_id             UUID        NOT NULL REFERENCES permission_type (id),
    duracion            VARCHAR(20) NOT NULL,
    fecha_desde         DATE        NOT NULL,
    fecha_hasta         DATE        NOT NULL,
    horas_solicitadas   INTEGER,
    detalles            VARCHAR(1000),
    horas_a_recuperar   INTEGER,
    horas_recuperadas   INTEGER     NOT NULL DEFAULT 0,
    dias_consumidos     INTEGER,
    estado              VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    aprobador_id        UUID,
    motivo_rechazo      VARCHAR(500),
    adjunto_document_id UUID,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_pr_employee       ON permission_request (employee_id);
CREATE INDEX idx_pr_estado         ON permission_request (estado);
CREATE INDEX idx_lb_employee_anio  ON leave_balance (employee_id, anio);

-- ---------- Seed PROVISIONAL del catálogo (editable) ----------
-- columnas: nombre, consume_dias, recuperable, requiere_adjunto, auto_aprobable
INSERT INTO permission_type (nombre, consume_dias, recuperable, requiere_adjunto, auto_aprobable) VALUES
    ('Vacaciones',           false, false, false, false),  -- constancia, no toca el banco, no recuperable
    ('Asuntos Personales',   true,  false, false, true),   -- consume banco de días; auto si ≥48h
    ('Cita Médica',          false, true,  true,  false),  -- horas a recuperar; requiere justificativo
    ('Emergencia Familiar',  false, false, false, false),
    ('Examen / Estudio',     false, true,  true,  true),
    ('Trámite Legal',        false, true,  false, true),
    ('Fuerza Mayor',         false, false, false, false),
    ('Otro',                 false, true,  false, false);

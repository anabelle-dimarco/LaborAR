-- =====================================================================
-- MS-4 OKRs + Tareas — esquema inicial
-- owner_id / assignee_id / autor_id / employee_id / task_id son refs lógicas (sin FK cruzada).
-- =====================================================================

CREATE TABLE period (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nombre       VARCHAR(60) NOT NULL,
    ciclo        VARCHAR(60),
    fecha_inicio DATE,
    fecha_fin    DATE,
    activo       BOOLEAN NOT NULL DEFAULT true
);

CREATE TABLE objective (
    id                   UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    titulo               VARCHAR(160) NOT NULL,
    descripcion          VARCHAR(1000),
    owner_id             UUID NOT NULL,
    period_id            UUID NOT NULL REFERENCES period (id),
    progreso             INTEGER NOT NULL DEFAULT 0,
    estado_salud         VARCHAR(20) NOT NULL DEFAULT 'EN_RIESGO',
    ultima_actualizacion TIMESTAMPTZ,
    created_at           TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at           TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE key_result (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    objective_id UUID NOT NULL REFERENCES objective (id) ON DELETE CASCADE,
    titulo       VARCHAR(200) NOT NULL,
    descripcion  VARCHAR(500),
    progreso     INTEGER
);

CREATE TABLE check_in (
    id                   UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    autor_id             UUID NOT NULL,
    fecha                DATE NOT NULL,
    victorias            VARCHAR(2000),
    impedimentos         VARCHAR(2000),
    comentarios_gerencia VARCHAR(2000),
    solicita_apoyo       BOOLEAN NOT NULL DEFAULT false,
    estado               VARCHAR(20) NOT NULL DEFAULT 'BORRADOR',
    created_at           TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at           TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE check_in_item (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    check_in_id  UUID NOT NULL REFERENCES check_in (id) ON DELETE CASCADE,
    objective_id UUID NOT NULL REFERENCES objective (id),
    progreso     INTEGER NOT NULL
);

CREATE TABLE task (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    titulo       VARCHAR(200) NOT NULL,
    descripcion  VARCHAR(1000),
    assignee_id  UUID NOT NULL,
    objective_id UUID NOT NULL REFERENCES objective (id),
    estado       VARCHAR(20) NOT NULL DEFAULT 'NO_INICIADO',
    prioridad    VARCHAR(10) NOT NULL DEFAULT 'MEDIA',
    fecha_limite DATE,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE calendar_event (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    titulo      VARCHAR(200) NOT NULL,
    descripcion VARCHAR(1000),
    fecha       DATE NOT NULL,
    hora_inicio TIME,
    hora_fin    TIME,
    task_id     UUID,
    employee_id UUID,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_objective_owner   ON objective (owner_id);
CREATE INDEX idx_objective_period  ON objective (period_id);
CREATE INDEX idx_kr_objective      ON key_result (objective_id);
CREATE INDEX idx_cii_checkin       ON check_in_item (check_in_id);
CREATE INDEX idx_cii_objective     ON check_in_item (objective_id);
CREATE INDEX idx_task_assignee     ON task (assignee_id);
CREATE INDEX idx_task_objective    ON task (objective_id);
CREATE INDEX idx_task_estado       ON task (estado);
CREATE INDEX idx_cal_fecha         ON calendar_event (fecha);

-- Seed de un período de ejemplo (editable)
INSERT INTO period (nombre, ciclo, fecha_inicio, fecha_fin) VALUES
    ('Q2 2026', 'Abril–Junio', '2026-04-01', '2026-06-30');

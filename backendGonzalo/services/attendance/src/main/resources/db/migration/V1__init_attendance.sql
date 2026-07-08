-- =====================================================================
-- MS-2 Asistencia + Horarios — esquema inicial
-- employee_id / permiso_id son referencias lógicas a otros MS (sin FK física).
-- =====================================================================

-- ---------- Horario mensual del empleado ----------
CREATE TABLE work_schedule (
    id             UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id    UUID        NOT NULL,
    anio           INTEGER     NOT NULL,
    mes            INTEGER     NOT NULL,
    zona_horaria   VARCHAR(64) NOT NULL,
    tolerancia_min INTEGER     NOT NULL DEFAULT 30,
    created_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (employee_id, anio, mes)
);

CREATE TABLE work_schedule_day (
    id               UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    work_schedule_id UUID    NOT NULL REFERENCES work_schedule (id) ON DELETE CASCADE,
    fecha            DATE    NOT NULL,
    es_laborable     BOOLEAN NOT NULL,
    hora_entrada     TIME,
    hora_salida      TIME,
    motivo           VARCHAR(20) NOT NULL DEFAULT 'NORMAL',
    UNIQUE (work_schedule_id, fecha)
);

-- ---------- Fichaje diario ----------
CREATE TABLE attendance_record (
    id             UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id    UUID        NOT NULL,
    fecha          DATE        NOT NULL,
    hora_entrada   TIME,
    fuente_entrada VARCHAR(20),
    hora_salida    TIME,
    fuente_salida  VARCHAR(20),
    total_minutos  INTEGER,
    estado         VARCHAR(20) NOT NULL DEFAULT 'SIN_MARCAR',
    observaciones  VARCHAR(500),
    justificacion  VARCHAR(500),
    permiso_id     UUID,
    created_by     UUID,
    created_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (employee_id, fecha)
);

CREATE TABLE attendance_break (
    id                   UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    attendance_record_id UUID        NOT NULL REFERENCES attendance_record (id) ON DELETE CASCADE,
    tipo                 VARCHAR(20) NOT NULL,
    inicio               TIME        NOT NULL,
    fin                  TIME
);

-- ---------- Alertas de irregularidad ----------
CREATE TABLE attendance_alert (
    id                   UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id          UUID        NOT NULL,
    tipo                 VARCHAR(30) NOT NULL,
    fecha                DATE        NOT NULL,
    detalle              VARCHAR(500),
    justificacion        VARCHAR(500),
    estado               VARCHAR(20) NOT NULL DEFAULT 'ACTIVA',
    attendance_record_id UUID,
    created_at           TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at           TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- ---------- Índices ----------
CREATE INDEX idx_ws_employee            ON work_schedule (employee_id);
CREATE INDEX idx_wsd_schedule           ON work_schedule_day (work_schedule_id);
CREATE INDEX idx_wsd_fecha              ON work_schedule_day (fecha);
CREATE INDEX idx_att_employee_fecha     ON attendance_record (employee_id, fecha);
CREATE INDEX idx_break_record           ON attendance_break (attendance_record_id);
CREATE INDEX idx_alert_employee_estado  ON attendance_alert (employee_id, estado);

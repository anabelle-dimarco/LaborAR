-- =====================================================================
-- MS-1 Empleados — esquema inicial
-- Áreas jerárquicas (auto-referenciadas) + empleados + documentos.
-- =====================================================================

-- ---------- Áreas / estructura organizacional (jerárquica) ----------
CREATE TABLE area (
    id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nombre            VARCHAR(120) NOT NULL,
    parent_id         UUID REFERENCES area (id),
    nivel             VARCHAR(20)  NOT NULL,           -- DIRECCION | SUPERVISION | SUBAREA
    lider_empleado_id UUID,                            -- soft-ref a employee.id (se asigna luego)
    descripcion       VARCHAR(500),
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at        TIMESTAMPTZ  NOT NULL DEFAULT now()
);

-- ---------- Empleados (núcleo del sistema) ----------
CREATE TABLE employee (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    legajo          VARCHAR(40)  NOT NULL UNIQUE,
    nombre_completo VARCHAR(160) NOT NULL,
    cargo           VARCHAR(120),
    area_id         UUID REFERENCES area (id),
    supervisor_id   UUID REFERENCES employee (id),     -- self-FK (jerarquía de mando)
    modalidad       VARCHAR(20),                       -- REMOTO | PRESENCIAL | HIBRIDO
    estado          VARCHAR(20)  NOT NULL DEFAULT 'ACTIVO',  -- ACTIVO | INACTIVO
    dni             VARCHAR(20),
    cuil            VARCHAR(20),
    email           VARCHAR(160) UNIQUE,
    telefono        VARCHAR(40),
    ubicacion       VARCHAR(120),
    fecha_ingreso   DATE,
    foto_url        VARCHAR(500),
    equipo          VARCHAR(120),
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT now()
);

-- ---------- Documentos del empleado ----------
CREATE TABLE document (
    id             UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id    UUID NOT NULL REFERENCES employee (id) ON DELETE CASCADE,
    tipo           VARCHAR(30)  NOT NULL,              -- CV | TITULO | RECIBO_SUELDO | OTRO
    nombre_archivo VARCHAR(255) NOT NULL,
    formato        VARCHAR(10)  NOT NULL,              -- PDF | JPG | PNG
    url            VARCHAR(500) NOT NULL,
    fecha_carga    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

-- ---------- Índices (filtros frecuentes, §7.2 del blueprint) ----------
CREATE INDEX idx_employee_area       ON employee (area_id);
CREATE INDEX idx_employee_supervisor ON employee (supervisor_id);
CREATE INDEX idx_employee_estado     ON employee (estado);
CREATE INDEX idx_area_parent         ON area (parent_id);
CREATE INDEX idx_document_employee   ON document (employee_id);

-- ---------- Seed PROVISIONAL de áreas (gap P-1: confirmar catálogo real) ----------
INSERT INTO area (id, nombre, nivel, descripcion) VALUES
    ('00000000-0000-0000-0000-000000000001', 'Dirección General', 'DIRECCION', 'Liderazgo estratégico y visión corporativa');

INSERT INTO area (nombre, parent_id, nivel) VALUES
    ('Operaciones',      '00000000-0000-0000-0000-000000000001', 'SUPERVISION'),
    ('Comercial',        '00000000-0000-0000-0000-000000000001', 'SUPERVISION'),
    ('Tecnología',       '00000000-0000-0000-0000-000000000001', 'SUPERVISION'),
    ('Recursos Humanos', '00000000-0000-0000-0000-000000000001', 'SUPERVISION');

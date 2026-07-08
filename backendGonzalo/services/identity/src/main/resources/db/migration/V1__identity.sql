-- Identity: tabla de usuarios del sistema.
-- El seed inicial de usuarios lo hace un runner en la app (necesita hashear con BCrypt).

CREATE TABLE app_user (
    id            UUID PRIMARY KEY,
    email         VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role          VARCHAR(20)  NOT NULL,
    employee_id   UUID,
    activo        BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMPTZ  NOT NULL,
    updated_at    TIMESTAMPTZ  NOT NULL
);

CREATE INDEX idx_app_user_employee ON app_user (employee_id);

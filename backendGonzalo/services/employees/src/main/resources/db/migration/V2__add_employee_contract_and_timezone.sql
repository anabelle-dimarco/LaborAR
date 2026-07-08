-- =====================================================================
-- MS-1 Empleados — atributos de contrato + ubicación/zona horaria
-- Necesarios para el cálculo de asistencia en MS-2 (jornada, tarde, horas).
-- =====================================================================

ALTER TABLE employee
    ADD COLUMN pais            VARCHAR(3),    -- enum Pais (AR, MX, CO, ...)
    ADD COLUMN zona_horaria    VARCHAR(64),   -- IANA (America/Argentina/Buenos_Aires)
    ADD COLUMN horas_semanales INTEGER,       -- horas semanales pactadas por contrato
    ADD COLUMN turno           VARCHAR(20);   -- enum Turno (MANANA | TARDE | COMPLETA)

-- Crea una base por microservicio (database-per-service).
-- Se ejecuta automáticamente la PRIMERA vez que se inicializa el volumen de Postgres.
-- En producción cada servicio debería tener además su propio usuario/credenciales.

-- MS-1 Empleados (activo)
CREATE DATABASE laborar_employees;

-- Identity / Auth (próximo)
CREATE DATABASE laborar_identity;

-- MS-2 Asistencia + Horarios (activo)
CREATE DATABASE laborar_attendance;

-- MS-3 Permisos (activo)
CREATE DATABASE laborar_permissions;

-- MS-4 OKRs + Tareas (activo)
CREATE DATABASE laborar_okrs;
-- CREATE DATABASE laborar_okrs;
-- (MS-5 Analytics no necesita base propia: lee de los demás)

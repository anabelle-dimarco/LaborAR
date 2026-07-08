# LaborAR — Backend (Java / Spring Boot 3)

Implementación del backend descrito en [BACKEND_ARCHITECTURE_BLUEPRINT.md](./BACKEND_ARCHITECTURE_BLUEPRINT.md).

## Stack
- **Java 21 (LTS)** · **Spring Boot 3.3** · **Maven**
- **Spring Cloud Gateway** (API Gateway / BFF)
- **Spring Data JPA / Hibernate** + **Flyway** (migraciones)
- **PostgreSQL** (una base por microservicio — *database-per-service*)
- **MapStruct** (mapeo entity↔DTO) + **Lombok**
- Identity service propio para Auth/JWT (RBAC de §1.3 del blueprint)

## Estructura del repositorio
```
backendGonzalo/
  services/
    gateway/               # Spring Cloud Gateway — punto único de entrada
    employees/             # MS-1 Empleados
    # attendance/  permissions/  okrs/  analytics/  identity/   (próximos)
  docker-compose.yml       # PostgreSQL (database-per-service)
  docker/                  # scripts de init de la DB
```

## Arquitectura en capas (por microservicio)
Cada servicio respeta **la misma separación de capas**, donde cada capa tiene **una sola responsabilidad**.
El flujo de una request es estrictamente unidireccional:

```
HTTP → [web/controller] → [service] → [repository] → DB
                ↑ dto ↓          ↑ mapper ↓     ↑ model/entity ↓
        [exception] (transversal)   [config] (transversal)
```

| Paquete | Capa | Responsabilidad | Qué NO debe hacer |
|---------|------|-----------------|-------------------|
| `web` | Presentación | Mapear endpoints REST, validar el DTO de entrada (`@Valid`), delegar al service y devolver el DTO de salida. | Contener lógica de negocio ni tocar repositorios/entidades. |
| `dto` | Contrato | Objetos de entrada (`*Request`) y salida (`*Response`). Definen la API pública. | Filtrar entidades JPA hacia afuera. |
| `mapper` | Conversión | Traducir entity↔DTO con MapStruct. | Reglas de negocio. |
| `service` | Aplicación / Negocio | Orquestar casos de uso, aplicar reglas, manejar `@Transactional`. Interfaz + implementación. | Conocer HTTP ni escribir SQL a mano. |
| `repository` | Persistencia | Acceso a datos vía Spring Data JPA (+ Specifications para filtros). | Reglas de negocio. |
| `model` | Dominio | Entidades JPA y enums del dominio. | Anotaciones de serialización web. |
| `config` | Transversal | Beans, seguridad, auditoría, CORS. | — |
| `exception` | Transversal | Excepciones de dominio + `@RestControllerAdvice` global. | — |

**Regla de oro:** una capa solo conoce a la inmediatamente inferior. `web` → `service` → `repository`.
Nunca `web` → `repository` directo.

## Cómo correr (local)
```bash
# 1. Variables de entorno
cp .env.example .env

# 2. Levantar PostgreSQL (crea automáticamente las bases por servicio)
docker compose up -d
#    (opcional) pgAdmin en http://localhost:5050 :
#    docker compose --profile tools up -d

# 3. Servicio de empleados (puerto 8081) — Flyway aplica V1 al arrancar
cd services/employees && mvn spring-boot:run

# 4. Gateway (puerto 8080)
cd services/gateway && mvn spring-boot:run
```
Los clientes consumen **siempre** el gateway: `http://localhost:8080/api/v1/...`

### Smoke test rápido
```bash
curl http://localhost:8080/api/v1/areas
curl -X POST http://localhost:8080/api/v1/employees \
  -H 'Content-Type: application/json' \
  -d '{"legajo":"E-001","nombreCompleto":"Ana Pérez","cargo":"Developer"}'
curl http://localhost:8080/api/v1/employees
```

## Base de datos
- **Motor:** PostgreSQL 16 (contenedor `laborar-postgres`).
- **Estrategia:** *database-per-service* — una base por microservicio (`laborar_employees`, `laborar_identity`, …) creadas por `docker/postgres/init/01-create-databases.sql`.
- **Migraciones:** **Flyway** versiona el esquema de cada servicio en `src/main/resources/db/migration`. Hibernate está en modo `validate` (no genera DDL).
- El esquema SQLite del prototipo front (`../laborar.db`) **no se usa**: este backend tiene su propio modelo.

## Endpoints del MS-1 Empleados (vía gateway `:8080`)
| Método | Ruta | Descripción |
|--------|------|-------------|
| GET | `/api/v1/areas` | Catálogo plano de áreas |
| GET | `/api/v1/org-chart` | Organigrama jerárquico |
| GET | `/api/v1/employees` | Listado paginado + filtros (`area`, `supervisor`, `estado`, `search`, `page`, `size`) |
| POST | `/api/v1/employees` | Crear empleado |
| GET | `/api/v1/employees/{id}` | Detalle del empleado |
| PATCH | `/api/v1/employees/{id}` | Actualización parcial |
| GET | `/api/v1/employees/{id}/dossier` | Expediente: empleado + documentos |
| GET | `/api/v1/employees/{id}/documents` | Listar documentos |
| POST | `/api/v1/employees/{id}/documents` | Subir documento (multipart: `tipo`, `file`) |
| GET | `/api/v1/employees/{id}/documents/{docId}/download` | Descargar/ver documento |
| DELETE | `/api/v1/employees/{id}/documents/{docId}` | Eliminar documento |

> Endpoints del perfil que **pertenecen a otros MS** (no a éste): `/employees/{id}/attendance` (MS-2),
> `/permissions` (MS-3), `/okrs` (MS-4), `/leave-balance` (MS-3).

## Estado
- [x] Gateway (ruteo + filtro JWT esqueleto, auth deshabilitada en dev)
- [x] Infra DB (docker-compose + Postgres, database-per-service)
- [x] **MS-1 Empleados completo**: Empleados (CRUD) + Áreas + Organigrama + Documentos + Dossier
- [ ] MS-2 Asistencia + Horarios
- [ ] MS-3 Permisos · MS-4 OKRs+Tareas · MS-5 Analytics
- [ ] Identity service (Auth/JWT) + activar RBAC — etapa final

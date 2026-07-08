# LaborAR — Backend Architecture Blueprint

> **Documento maestro de arquitectura backend.**
> Elaborado mediante análisis exhaustivo (archivo por archivo) de las 26 pantallas Stitch en
> `backendGonzalo/stitch_proyecto/` + el sistema de diseño `enterprise_logic/DESIGN.md`.
>
> **Regla de rigor aplicada:** todo lo afirmado aquí está respaldado por HTML o imagen de una vista
> concreta. Lo no respaldado se marca explícitamente como **[INFERENCIA]** o se deriva a la sección
> **§8 Gap Analysis / Preguntas de diseño**. No se inventó funcionalidad.
>
> Fecha de análisis: 2026-06-16 · Stack objetivo: Node.js + PostgreSQL · Arquitectura: Clean/Modular + SOLID

---

## 1. Contexto y Alcance

### 1.1 Propósito de la aplicación
**LaborAR** (branding interno: *"Enterprise Operations" / "Enterprise HR"*) es una plataforma de
**gestión de operaciones de Recursos Humanos y desempeño** para una organización mediana
(las vistas muestran 32 empleados en un equipo y 124 en el directorio total).

Combina cuatro capacidades que en el mercado suelen estar separadas:
1. **Control horario / asistencia** (fichaje, irregularidades, reportes).
2. **Gestión de ausencias y permisos** con flujo de aprobación y recuperación de horas.
3. **Gestión estratégica por OKRs** (objetivos, key results, check-ins, tareas).
4. **Gestión de personas** (directorio, perfiles, documentación, organigrama).

> **Contexto regional:** la vista de perfil usa **DNI** y **CUIL** y domicilio *"Buenos Aires, AR"* →
> el dominio es **argentino**. Esto impacta validaciones (formato CUIL, legajo) y normativa laboral.

> **Señal de dominio educativo:** el organigrama incluye un área **"Bienestar Académico"**
> (Soporte Estudiantil, Seguimiento Académico) y el sidebar incluye **"Cursos"**. Sugiere que el
> cliente es una **institución educativa**. Ver §8 (ambigüedad de áreas).

### 1.2 Roles / Personas (extraídos de los avatares y títulos de cada vista)
| Rol | Evidencia en UI | Capacidades observadas |
|-----|-----------------|------------------------|
| **Asesor / Empleado** | "Juan Delgado · Asesor Senior" (marcación, formulario permiso) | Fichar entrada/salida, ver su asistencia, solicitar permisos, hacer check-in de sus OKRs |
| **Supervisor** | "Marcos Rivera · Supervisor Senior" (dashboard, asistencia equipo) | Ver equipo en tiempo real, aprobar/rechazar permisos, revisar alertas, ver OKRs del equipo |
| **RRHH / HR Manager** | "Admin User · HR Manager" (directorio, perfil, detalle asistencia) | ABM de empleados, gestión documental, marcación manual, reportes mensuales |
| **Dirección** | "Vista de Dirección OKRs", "Elena Rodriguez · Directora General" (organigrama) | Visión consolidada de OKRs y estructura organizacional |

> Los 4 roles comparten el **mismo shell de navegación** (sidebar idéntico en todas las vistas),
> pero el contenido y las acciones disponibles cambian → **autorización basada en roles (RBAC)** obligatoria.
> El detalle completo de permisos se especifica a continuación (§1.3).

### 1.3 Control de Acceso y Permisos (RBAC)

> Los permisos se infieren de **qué rol aparece como usuario en cada pantalla** del diseño Stitch. No
> hay una vista que defina permisos explícitamente → los puntos sin evidencia directa se marcan como
> **[POR CONFIRMAR]** y se consolidan en §8. La matriz de endpoints (§1.3.2) referencia los endpoints
> definidos formalmente en §3.

#### 1.3.1 Modelo de autorización
El control de acceso combina **dos capas** que deben evaluarse en orden:

1. **RBAC (rol → acción):** ¿el rol del usuario tiene permitido invocar este endpoint?
2. **Ownership / Scope (alcance de datos):** dentro de lo permitido, ¿sobre **qué registros**?
   Un supervisor puede listar asistencias, pero **solo de su equipo**.

```
Request → [AuthGuard: JWT válido] → [RolesGuard: rol permitido] → [ScopeGuard/Policy: ownership] → Handler
```

**Roles:**
| Código | Rol | Descripción |
|--------|-----|-------------|
| `asesor` | Asesor / Empleado | Usuario operativo. Solo opera sobre sus propios datos. |
| `supervisor` | Supervisor | Gestiona a los empleados cuyo `supervisor_id` apunta a él. |
| `rrhh` | RRHH / HR Manager | Administración de personas, asistencia y reportes. Alcance global. |
| `direccion` | Dirección | Visión consolidada de solo lectura (estrategia, no operación). |

> **[POR CONFIRMAR — P-13]** ¿Existe un rol `admin`/IT (gestión de usuarios, roles, configuración)
> distinto de `rrhh`? En el diseño "Admin User" y "HR Manager" son la misma persona. Hasta confirmarlo,
> las capacidades de administración recaen en `rrhh`.

**Convenciones de la matriz:**
- ✅ **Permitido** (alcance global o no aplica ownership)
- 🟦 **Permitido — solo propio** (`resource.employee_id == user.employee_id`)
- 🟨 **Permitido — solo su equipo** (`resource.employee.supervisor_id == user.employee_id`)
- 👁️ **Permitido — solo lectura** (consolidado, sin mutar)
- ❌ **Denegado**

**Jerarquía de alcance:** `asesor (propio) ⊂ supervisor (equipo) ⊂ rrhh (global)`.
`direccion` es ortogonal: alcance global **pero solo lectura**. Implicación: un endpoint permitido a
`asesor` con scope "propio" suele estar permitido a `supervisor` sobre su equipo y a `rrhh` global —
**salvo** acciones exclusivas (fichar es solo del asesor; marcación manual es solo de RRHH).

#### 1.3.2 Matriz de permisos por endpoint
> Endpoints definidos formalmente en §3. Prefijo `/api/v1`.

**Auth & Sesión**
| Endpoint | asesor | supervisor | rrhh | direccion |
|----------|:--:|:--:|:--:|:--:|
| `POST /auth/login` | público | público | público | público |
| `POST /auth/logout` | ✅ | ✅ | ✅ | ✅ |
| `GET /auth/me` | ✅ | ✅ | ✅ | ✅ |

**Empleados**
| Endpoint | asesor | supervisor | rrhh | direccion |
|----------|:--:|:--:|:--:|:--:|
| `GET /employees` (listado) | ❌ | 🟨 equipo | ✅ | 👁️ |
| `POST /employees` | ❌ | ❌ | ✅ | ❌ |
| `GET /employees/:id` | 🟦 | 🟨 | ✅ | 👁️ |
| `PATCH /employees/:id` | ❌ ¹ | ❌ | ✅ | ❌ |
| `GET /employees/:id/attendance` | 🟦 | 🟨 | ✅ | 👁️ |
| `GET /employees/:id/permissions` | 🟦 | 🟨 | ✅ | 👁️ |
| `GET /employees/:id/okrs` | 🟦 | 🟨 | ✅ | 👁️ |
| `GET /employees/:id/leave-balance` | 🟦 | 🟨 | ✅ | ❌ |
| `GET /employees/:id/documents` | 🟦 | ❌ | ✅ | ❌ |
| `POST /employees/:id/documents` | 🟦 ² | ❌ | ✅ | ❌ |
| `DELETE /employees/:id/documents/:docId` | ❌ | ❌ | ✅ | ❌ |

¹ El asesor edita su perfil solo vía `PATCH /employees/me` (subconjunto de campos: foto, teléfono). **[POR CONFIRMAR — P-14]**
² El dropzone de carga aparece en el perfil; el asesor podría subir sus propios documentos. **[POR CONFIRMAR — P-15]**

**Organigrama**
| Endpoint | asesor | supervisor | rrhh | direccion |
|----------|:--:|:--:|:--:|:--:|
| `GET /org-chart` | 👁️ | 👁️ | ✅ | 👁️ |
| `GET /areas` | 👁️ | 👁️ | ✅ | 👁️ |
| `GET /employees/:id/dossier` ("Ver Expediente") | ❌ | 🟨 | ✅ | 👁️ |

**Asistencia**
| Endpoint | asesor | supervisor | rrhh | direccion |
|----------|:--:|:--:|:--:|:--:|
| `POST /attendance/check-in` | ✅ propio | ✅ propio | ✅ propio | ❌ ³ |
| `POST /attendance/check-out` | ✅ propio | ✅ propio | ✅ propio | ❌ ³ |
| `GET /attendance/me/today` | 🟦 | 🟦 | 🟦 | ❌ |
| `GET /attendance/me` (semana/mes) | 🟦 | 🟦 | 🟦 | ❌ |
| `GET /attendance/team` | ❌ | 🟨 | ✅ | 👁️ |
| `GET /attendance/team/summary` | ❌ | 🟨 | ✅ | 👁️ |
| `POST /attendance/:id/manual` (marcación manual) | ❌ | ❌ | ✅ | ❌ |
| `GET /attendance/alerts` | ❌ | 🟨 | ✅ | 👁️ |
| `POST /attendance/alerts/:id/review` | ❌ | 🟨 | ✅ | ❌ |
| `POST /attendance/alerts/:id/request-justification` | ❌ | 🟨 | ✅ | ❌ |
| `GET /reports/attendance/monthly` | ❌ | 🟨 | ✅ | 👁️ |
| `GET /reports/attendance/export` | ❌ | ❌ | ✅ | 👁️ |

³ Dirección no aparece fichando en ningún diseño. Si un director también es empleado operativo, se le
puede otorgar el fichaje propio. **[POR CONFIRMAR — P-16]**

**Permisos**
| Endpoint | asesor | supervisor | rrhh | direccion |
|----------|:--:|:--:|:--:|:--:|
| `GET /permissions/types` | ✅ | ✅ | ✅ | 👁️ |
| `POST /permissions` (solicitar) | ✅ propio | ✅ propio | ✅ propio | ❌ |
| `GET /permissions/me` | 🟦 | 🟦 | 🟦 | ❌ |
| `GET /permissions` (pendientes a aprobar) | ❌ | 🟨 | ✅ | 👁️ |
| `GET /permissions/:id` | 🟦 | 🟨 | ✅ | 👁️ |
| `POST /permissions/:id/approve` | ❌ | 🟨 | ✅ ⁴ | ❌ |
| `POST /permissions/:id/reject` | ❌ | 🟨 | ✅ ⁴ | ❌ |
| `GET /permissions/coverage-alerts` | ❌ | 🟨 | ✅ | 👁️ |
| `GET /reports/permissions` | ❌ | ❌ | ✅ | 👁️ |

⁴ **[POR CONFIRMAR — P-6]** ¿RRHH también aprueba/rechaza, o solo el supervisor? ¿Quién aprueba cuando
el solicitante **es** supervisor (escalar a Dirección o a RRHH)? Crítico para el flujo.

**OKRs / Check-ins**
| Endpoint | asesor | supervisor | rrhh | direccion |
|----------|:--:|:--:|:--:|:--:|
| `GET /objectives` | 🟦 propios | 🟨 equipo | 👁️ | 👁️ |
| `POST /objectives` | ❌ | ✅ ⁵ | ❌ | ✅ ⁵ |
| `GET /objectives/:id` | 🟦 | 🟨 | 👁️ | 👁️ |
| `GET /objectives/:id/key-results` | 🟦 | 🟨 | 👁️ | 👁️ |
| `POST /objectives/:id/check-ins` (enviar) | 🟦 | 🟦 | ❌ | ❌ |
| `PATCH /check-ins/:id` (borrador) | 🟦 | 🟦 | ❌ | ❌ |
| `GET /okrs/dashboard` | ❌ | 🟨 | 👁️ | ✅ |

⁵ Quién **crea/asigna** objetivos (¿supervisor, dirección, o ambos?) no está explícito en una pantalla
de alta. **[POR CONFIRMAR — P-17]**

**Tareas / Calendario**
| Endpoint | asesor | supervisor | rrhh | direccion |
|----------|:--:|:--:|:--:|:--:|
| `GET /tasks` | 🟦 propias | 🟨 equipo | 👁️ | 👁️ |
| `POST /tasks` | 🟦 ⁶ | 🟨 | ❌ | ❌ |
| `PATCH /tasks/:id` | 🟦 asignadas | 🟨 | ❌ | ❌ |
| `GET /tasks/summary` | 🟦 | 🟨 | 👁️ | 👁️ |
| `GET /calendar` | 🟦 | 🟨 | 👁️ | 👁️ |
| `POST /calendar` | 🟦 | 🟨 | ❌ | ❌ |

⁶ El FAB "Nueva Tarea" aparece en vistas de asesor y supervisor. ¿El asesor crea tareas propias o solo
las recibe asignadas? **[POR CONFIRMAR — P-18]**

**Dashboard & Notificaciones**
| Endpoint | asesor | supervisor | rrhh | direccion |
|----------|:--:|:--:|:--:|:--:|
| `GET /dashboard/summary` | ❌ ⁷ | 🟨 | ✅ | 👁️ |
| `GET /dashboard/strategic-okrs` | ❌ | 🟨 | 👁️ | ✅ |
| `GET /dashboard/attendance-alerts` | ❌ | 🟨 | ✅ | 👁️ |
| `GET /notifications` | 🟦 | 🟦 | 🟦 | 🟦 |
| `POST /notifications/:id/read` | 🟦 | 🟦 | 🟦 | 🟦 |

⁷ El Dashboard de Operaciones tiene como usuario a un Supervisor. El asesor tiene su propia "home"
(marcación + métricas), no este dashboard agregado. **[POR CONFIRMAR — P-19]**

#### 1.3.3 Reglas de ownership / scope (detalle de implementación)
Cada regla define el predicado que el `ScopeGuard` (o las *policies* del caso de uso) aplica **después**
de pasar el `RolesGuard`.

| Símbolo | Predicado a aplicar | Aplica a roles |
|---------|---------------------|----------------|
| 🟦 propio | `resource.employee_id === ctx.user.employee_id` | `asesor`, y cualquier rol sobre "/me" |
| 🟨 equipo | `resource.employee.supervisor_id === ctx.user.employee_id` | `supervisor` |
| ✅ global | sin filtro adicional | `rrhh` |
| 👁️ lectura | sin filtro, pero **solo verbos GET**; bloquear POST/PATCH/DELETE | `direccion` |

**Notas críticas:**
- **IDOR:** todo endpoint con `:id` debe validar ownership **antes** de devolver datos. Nunca confiar
  en que la UI ocultó el botón.
- **Equipo transitivo:** definir si "equipo" del supervisor es **directo** (subordinados inmediatos) o
  **toda la rama** del organigrama (3 niveles). **[POR CONFIRMAR — P-20]**
- **Sello de servidor (RN-A2):** en `check-in/out` la identidad y la hora las pone el backend desde el
  JWT; el body del cliente no puede sobrescribir `employee_id` ni el timestamp.
- **Dirección = solo lectura:** un guard rechaza métodos mutadores para el rol `direccion`, evitando
  marcar ❌ endpoint por endpoint.

#### 1.3.4 Implementación sugerida (NestJS)
```ts
// roles.enum.ts
export enum Role { ASESOR = 'asesor', SUPERVISOR = 'supervisor', RRHH = 'rrhh', DIRECCION = 'direccion' }

// @Roles() + RolesGuard cubren la capa 1 (RBAC)
@Roles(Role.SUPERVISOR, Role.RRHH)
@UseGuards(JwtAuthGuard, RolesGuard, ScopeGuard)
@Get('attendance/team')
getTeamAttendance(@CurrentUser() user: AuthUser, @Query() q: TeamQuery) { ... }
```
```ts
// ScopeGuard (capa 2: ownership) — pseudocódigo
canActivate(ctx) {
  const { user } = ctx.req;
  if (user.role === Role.RRHH) return true;                  // global
  if (user.role === Role.DIRECCION) return isReadOnly(ctx);  // solo GET
  if (user.role === Role.SUPERVISOR) ctx.req.scope = { supervisorId: user.employeeId };
  if (user.role === Role.ASESOR)     ctx.req.scope = { employeeId: user.employeeId };
  return true; // el repositorio aplica ctx.req.scope en el WHERE
}
```
- El **scope** se inyecta en el request y el **repositorio lo aplica en el `WHERE`** → el filtrado
  ocurre en la base de datos, no en memoria (escalable + seguro).
- Los casos de uso reciben el scope por parámetro (DIP): no conocen NestJS ni el JWT.

#### 1.3.5 Resumen rol → módulos (alto nivel)
| Módulo | asesor | supervisor | rrhh | direccion |
|--------|:--:|:--:|:--:|:--:|
| Fichaje propio | ✅ | ✅ | ✅ | ❌ |
| Asistencia de equipo | ❌ | 🟨 | ✅ | 👁️ |
| Marcación manual | ❌ | ❌ | ✅ | ❌ |
| Alertas de irregularidades | ❌ | 🟨 | ✅ | 👁️ |
| Solicitar permiso | ✅ | ✅ | ✅ | ❌ |
| Aprobar/Rechazar permiso | ❌ | 🟨 | ✅⁴ | ❌ |
| ABM empleados / documentos | ❌ | ❌ | ✅ | ❌ |
| Check-in OKR propio | 🟦 | 🟦 | ❌ | ❌ |
| Seguimiento OKR de equipo | ❌ | 🟨 | ❌ | ✅ |
| Consolidado OKR / Productividad | ❌ | 🟨 | 👁️ | ✅ |
| Reportes / Exportar | ❌ | ❌ | ✅ | 👁️ |
| Organigrama | 👁️ | 👁️ | ✅ | 👁️ |
| Notificaciones | 🟦 | 🟦 | 🟦 | 🟦 |

### 1.4 Descomposición en Microservicios (bounded contexts)

El sistema se organiza en **5 microservicios de dominio** + servicios transversales. El criterio de
corte es la **cohesión de negocio** y el **volumen de información** de cada contexto.

| # | Microservicio | Contiene | Pantallas que lo respaldan |
|---|---------------|----------|----------------------------|
| **MS-1** | **Empleados** (`employees`) | Empleados, Áreas/Sub-áreas, Documentos, Organigrama | lista_de_empleados, perfil_de_empleado (×2), organigrama_interactivo |
| **MS-2** | **Asistencia + Horarios** (`attendance`) | Fichaje, registros, alertas/irregularidades, **horarios/turnos** | marcacion_asesor, detalle_asistencia_empleado, asistencia_del_equipo, alertas_irregularidades, reporte_mensual_rrhh (×2) + *Horarios* |
| **MS-3** | **Permisos** (`permissions`) | Solicitudes, flujo de aprobación, saldos, recuperación de horas | formulario_permiso_asesor, aprobacion_permisos_supervisor (×2), reporte_rrhh_permisos |
| **MS-4** | **OKRs + Tareas** (`okrs`) | Objectives, Key Results, Check-ins, **Tareas** y su calendario | check_in_okrs (×4), tareas_por_okr (×3), vista_direccion_okrs, calendario_de_tareas (×2) |
| **MS-5** | **Dashboard / Analytics** (`analytics`) | Paneles, dashboards, KPIs, productividad y todo lo "visual" (solo lectura) | laborar_dashboard_principal, panel_de_productividad (×2) |

**Servicios transversales (cross-cutting):**
- **Identity/Auth** — usuarios, roles, JWT (soporta el RBAC de §1.3).
- **Notifications** — campana + alertas in-app (presente en el topbar de todas las vistas).

**Decisiones de agrupación (según lo definido para esta arquitectura):**
- **Tareas vive DENTRO de OKRs** (MS-4): toda tarea se asocia a un OKR/KR; comparten dominio y volumen.
  El calendario de tareas también vive acá (es agenda de tareas, transaccional).
- **Productividad se fusiona en Dashboard/Analytics** (MS-5): ambas son agregaciones de **solo lectura**
  que no poseen tablas propias; consumen datos de Asistencia, Permisos y OKRs.
- **Asistencia absorbe Horarios** (MS-2): el ítem "Horarios" del sidebar no tenía pantalla propia, pero
  la lógica de turno/jornada es **prerequisito** del cálculo de tarde/ausente/horas extra → se modela
  aquí (ver §2.2 `WorkSchedule` y §4.1). Esto **resuelve parcialmente el gap P-5**.
- **Permisos queda como MS independiente** por su extensión (4 pantallas, saldos, recuperación, reportes).
- **Empleados** se mantiene como MS independiente (núcleo maestro del que dependen los demás).

| Ítem de sidebar sin pantalla | Destino |
|------------------------------|---------|
| **Horarios** | ✅ Absorbido por **MS-2 Asistencia** |
| Recursos, Flujos, Cursos | ⚠️ **Fuera de alcance** — roadmap (§7 y §8 P-9) |

### 1.5 Navegación global (sidebar — idéntico en todas las vistas)
`Dashboard · Empleados · Asistencia · Horarios · Calendario · Recursos · Flujos · OKRs · Cursos · Permisos`
+ pie: `Perfil/Configuración · Cerrar Sesión`.

> **Hallazgo crítico:** 4 ítems de menú (**Horarios, Recursos, Flujos, Cursos**) **no tienen pantalla
> de diseño asociada**. De ellos, **Horarios se incorpora a MS-2 Asistencia** (es prerequisito del
> cálculo de jornada, §2.2/§4.1). **Recursos, Flujos y Cursos** quedan fuera del MVP → roadmap (§7).

### 1.6 Variantes de pantalla (deduplicación)
Las pantallas con sufijo `_navegacion_unificada` / `_navegacion_actualizada` / `_version_corregida`
son **iteraciones visuales de la misma funcionalidad** (cambia el shell de navegación, no el modelo
de datos ni las acciones). Para el backend se tratan como **una sola** capacidad lógica.

---

## 2. Análisis de Entidades y Modelado de Datos (ERD conceptual)

### 2.1 Diagrama de relaciones (textual)

> Las cajas se agrupan por **microservicio** (§1.4). `Employee` (MS-1) es la **identidad maestra**: los
> demás MS lo referencian por `employee_id` (sin FK física cruzada entre bases distintas).

```
  identity                 ┌──────────────┐
  (transversal)            │     User     │  (credenciales + rol)
                           └──────┬───────┘
                                  │ 1:1
   ── MS-1 Empleados ────────────────────────────────────────────────
                           ┌──────▼───────┐        ┌────────────────┐
          supervisor_id ──>│   Employee   │───────>│  Area / SubArea │ (jerárquica)
          (self-FK)        └──────┬───────┘  N:1   └────────────────┘
                                  │  (referenciado por employee_id desde los demás MS)
   ┌──────────────┬──────────────┼──────────────┬───────────────┬───────────────┐
   │1:N           │1:N           │1:N           │1:N            │1:N            │1:N
   │              │              │              │               │               │
── MS-2 Asistencia+Horarios ──   ── MS-3 Permisos ──   ── MS-4 OKRs+Tareas ──   MS-1
┌──▼──────────┐┌──▼─────────┐  ┌──▼───────────┐┌──▼─────────┐┌──▼─────────┐┌──▼─────────┐
│Attendance   ││WorkSchedule│  │PermissionReq ││LeaveBalance││ Task       ││ Document   │
│Record       ││/Shift      │  │              ││(1:1 ó 1:N) ││            ││            │
└──┬───────┬──┘└────────────┘  └──────────────┘└────────────┘└──┬─────────┘└────────────┘
   │1:N    │ usa turno                                          │N:1
┌──▼──────┐│                                              ┌─────▼──────┐┌────────────┐┌────────────┐
│Attendance││                                             │ KeyResult  ││ CheckIn    ││CalendarEv. │
│Alert    │┘ (cruza marca real vs WorkSchedule)           └─────┬──────┘│ (autor)    ││(liga Task) │
└─────────┘                                                     │N:1     └─────┬──────┘└────────────┘
                                                          ┌─────▼──────┐       │
                                                          │ Objective  │<──────┘ N:1 → Area/Owner
                                                          │  (OKR)     │
                                                          └────────────┘
── transversal ──   ┌──────────────┐
                    │ Notification │ (genérica, polimórfica)
                    └──────────────┘
── MS-5 Analytics/Dashboard: SIN tablas propias — agrega datos de MS-2/3/4 vía API o réplica de lectura ──
```

### 2.2 Detalle de entidades (atributos respaldados por la UI)

#### `User` — autenticación y rol
| Campo | Tipo | Origen / Nota |
|-------|------|---------------|
| id | UUID PK | |
| email | string unique | login (inferido del flujo "Cerrar Sesión") |
| password_hash | string | **[INFERENCIA]** — no hay pantalla de login en el set, pero "Cerrar Sesión" la implica |
| role | enum(`asesor`,`supervisor`,`rrhh`,`direccion`) | derivado de los 4 títulos de cargo observados |
| employee_id | FK → Employee (nullable) | un usuario operativo ES un empleado |
| is_active | bool | |

#### `Employee` — núcleo del sistema
| Campo | Tipo | Evidencia |
|-------|------|-----------|
| id | UUID PK | "ID: #8821" en tabla de permisos (legajo visible) |
| legajo / employee_code | string unique | "ID: #8821", "#9102" |
| nombre_completo | string | todas las vistas |
| cargo | string | "Senior Frontend Developer", "Especialista en Nómina" |
| area_id | FK → Area | columna "Área": Tecnología, RRHH, Operaciones, Diseño UX/UI |
| supervisor_id | FK → Employee (self) | columna "Supervisor"; perfil "Supervisor: Julián Gomez" |
| modalidad | enum(`remoto`,`presencial`,`hibrido`) | badges "Remoto/Presencial/Híbrido (3x2)" |
| estado | enum(`activo`,`inactivo`) | badge "Activo/Inactivo" |
| dni | string | perfil: "34.567.890" |
| cuil | string | perfil: "27-34567890-5" |
| email | string | "m.benetti@laborar.com" |
| telefono | string | "+54 11 4455-8899" |
| ubicacion | string | "Buenos Aires, AR" |
| fecha_ingreso | date | "15 de Mar, 2021" |
| foto_url | string | avatares en todas las tablas |
| equipo / team | string o FK | "Product Experience Team • 8 integrantes" |

#### `Area` / `SubArea` — estructura organizacional (jerárquica)
| Campo | Tipo | Evidencia (organigrama) |
|-------|------|-------------------------|
| id | UUID PK | |
| nombre | string | Dirección, Operaciones, Comercial, Tecnología, Marketing, RRHH, Bienestar Académico |
| parent_id | FK self (nullable) | jerarquía 3 niveles: Dirección → Supervisores → Sub-áreas |
| nivel | enum(`direccion`,`supervision`,`subarea`) | 3 niveles visibles en el organigrama |
| lider_id | FK → Employee | cada nodo tiene un responsable con foto/cargo |
| descripcion | string | "Liderazgo estratégico y visión corporativa global" |

> ⚠️ **Inconsistencia detectada:** las áreas del directorio (Tecnología, RRHH, Operaciones, Diseño
> UX/UI) **no coinciden** con las del organigrama (Marketing, RRHH, Bienestar Académico, Tecnología).
> Ver §8 P-1.

#### `AttendanceRecord` — registro de fichaje diario
| Campo | Tipo | Evidencia |
|-------|------|-----------|
| id | UUID PK | |
| employee_id | FK → Employee | |
| fecha | date | "22/05/2024" |
| hora_entrada | time (nullable) | "09:02" |
| fuente_entrada | enum(`app`,`manual_rrhh`,`biometrico`) | badges "APP" / "MANUAL RRHH"; alertas citan "biométrico central" |
| hora_salida | time (nullable) | "18:05" / "--:--" |
| fuente_salida | enum(...) | misma lógica |
| total_horas | interval (derivado) | "9h 03m" |
| estado | enum(`completo`,`presente`,`tarde`,`sin_salida`,`ausente`,`permiso`,`sin_marcar`) | badges en detalle + asistencia equipo |
| observaciones | text | "Olvido de registro entrada", "Injustificado", "Cita Médica" |
| permiso_id | FK → PermissionRequest (nullable) | filas con estado "Permiso" → "Cita Médica" |
| justificacion | text (nullable) | marcaciones manuales en alertas |
| created_by | FK → User | distingue auto-fichaje de carga manual de RRHH |

> **Estado en tiempo real (asistencia del equipo):** `Conectado ahora`, `Ausente`, `Con permiso`,
> `Sin marcar` → es un **estado calculado del día en curso** (no se persiste como columna nueva;
> se deriva de si hay entrada sin salida + permisos vigentes). Refresco "automático cada 30s".

#### `WorkSchedule` / `Shift` — horario/turno del empleado *(módulo Horarios, dentro de MS-2)*
> El sidebar incluye "Horarios" pero **no hay pantalla de diseño** que lo detalle. Se modela aquí
> porque es el **prerequisito** para calcular `tarde`, `ausente`, `horas extra` y la tolerancia de
> +15 min (RN-A5/RN-AL3). Atributos **[INFERENCIA fundamentada]** — confirmar con el cliente (P-5).

| Campo | Tipo | Origen / Nota |
|-------|------|---------------|
| id | UUID PK | |
| employee_id | FK → Employee | a quién aplica el turno |
| nombre | string | p. ej. "Turno Mañana" (citado en alertas: "Ausencia detectada: Turno Mañana") |
| hora_entrada_pactada | time | "17:30 pactada" (dashboard, alerta de inconsistencia) |
| hora_salida_pactada | time | idem |
| dias_semana | int[] / bitmask | días laborales aplicables |
| tolerancia_min | int default 15 | "Retraso recurrente (+15 min)" → tolerancia configurable |
| vigencia_desde / vigencia_hasta | date | permite cambios de turno en el tiempo |

> Relación con `AttendanceRecord`: el cálculo de `estado` (tarde/ausente) y `horas extra` se hace
> **cruzando la marca real contra el `WorkSchedule` vigente** de ese empleado en esa fecha.

#### `AttendanceAlert` — irregularidades (entidad derivada/materializada)
| Campo | Tipo | Evidencia (pantalla alertas) |
|-------|------|------------------------------|
| id | UUID PK | "14 alertas activas" |
| employee_id | FK | |
| tipo | enum(`entrada_sin_salida`,`ausencia_sin_permiso`,`marcacion_manual_pendiente`) | 3 columnas de la grilla |
| fecha | date | |
| detalle | text | "Falta injustificada acumulada · Segunda incidencia en el mes" |
| justificacion | text (nullable) | "Falla de conexión en el biométrico central" |
| estado | enum(`activa`,`revisada`,`resuelta`) | botón "MARCAR COMO REVISADO" |
| attendance_record_id | FK (nullable) | vínculo al registro afectado |

#### `PermissionRequest` — solicitud de permiso / ausencia
| Campo | Tipo | Evidencia |
|-------|------|-----------|
| id | UUID PK | |
| employee_id | FK | |
| tipo | enum | formulario: `medical`, `personal`, `family`, `study`, `other`; tablas añaden `legal`, `fuerza_mayor`, `vacaciones` |
| fecha_solicitada | date | input `type=date` "Fecha Solicitada" |
| detalles | text | textarea "Detalles Adicionales" |
| fecha_recuperacion | date (nullable) | "Propuesta de Recuperación de Horas" |
| horas_a_recuperar | decimal (nullable) | input number "Cantidad de Horas (hs)" |
| horas_recuperadas | decimal default 0 | barra "60% Recuperado" en tabla supervisor |
| estado | enum(`pendiente`,`aprobado`,`rechazado`) | badges + flujo aprobar/rechazar |
| aprobador_id | FK → User (nullable) | |
| motivo_rechazo | text (nullable) | historial: "Rechazado • Falta Justificativo" |
| adjunto_url | string (nullable) | **[INFERENCIA]** — "Adjuntar Reporte" en OKR y "Falta Justificativo" sugieren adjuntos |
| created_at | timestamp | "24 Oct, 2023" |

#### `LeaveBalance` — saldo de días/horas por empleado
| Campo | Tipo | Evidencia (formulario permiso + perfil) |
|-------|------|------------------------------------------|
| employee_id | FK | |
| periodo | string | "REMANENTE 2023-24" |
| dias_total_anual | int | "Total Anual: 22 días" |
| dias_consumidos | int | "Consumidos: 10 días" |
| dias_disponibles | int (derivado) | "12 Días Disponibles" |
| vacaciones_disponibles | int | "14 Días" + "Próximo vencimiento: 31 Dic 2024" |
| fecha_vencimiento | date | |
| licencias_medicas_mes | int | "Licencias Médicas: 2 Días" |

#### `Objective` (OKR)
| Campo | Tipo | Evidencia (check-in + dashboard) |
|-------|------|----------------------------------|
| id | UUID PK | |
| titulo | string | "Escalabilidad de Infraestructura AR" |
| descripcion | string | "Optimizar el tiempo de renderizado en un 40%" |
| owner_id / area_id | FK | "ÁREA COMERCIAL" en check-in |
| periodo | string | "Q2 2026" |
| ciclo | string | "Ciclo Abril–Junio" |
| estado_salud | enum(`saludable`,`precaucion`,`en_riesgo`) | badges Saludable/En Riesgo/Precaución |
| progreso | int 0–100 | "82%", barra + slider |
| ultima_actualizacion | timestamp | "Hace 6 días" |

#### `KeyResult`
| Campo | Tipo | Evidencia (perfil → tab OKRs) |
|-------|------|-------------------------------|
| id | UUID PK | |
| objective_id | FK → Objective | |
| titulo | string | "KR 1: ACCESIBILIDAD — Lograr puntaje AA en WCAG" |
| progreso | int 0–100 | "75% COMPLETADO" |

> **[INFERENCIA / ambigüedad]:** el progreso aparece a veces a nivel Objective (check-in) y a veces a
> nivel KR (perfil). El modelo correcto es **progreso del Objective = agregación de sus KRs**. Ver §8 P-4.

#### `CheckIn` — registro semanal de avance de OKR
| Campo | Tipo | Evidencia (check_in_de_okrs) |
|-------|------|------------------------------|
| id | UUID PK | "Check-in Semanal de OKRs" |
| objective_id | FK | |
| autor_id | FK → Employee | |
| semana / fecha | date | periodicidad semanal |
| progreso_reportado | int | slider `type=range` |
| victorias | text | textarea "Victorias de la Semana" |
| impedimentos | text | textarea "Impedimentos y Retos" |
| comentarios_gerencia | text | "Comentarios para Gerencia" |
| solicita_apoyo | bool | botón "Solicitar Apoyo" |
| estado | enum(`borrador`,`enviado`) | "Guardar Borrador" / "Enviar Check-in" |

#### `Task` — tarea operativa ligada a OKR
| Campo | Tipo | Evidencia (tareas_por_okr) |
|-------|------|----------------------------|
| id | UUID PK | |
| titulo | string | "Finalizar Roadmap Q4" |
| descripcion | string | "Definir prioridades para el mercado Latam" |
| assignee_id | FK → Employee | columna "Empleado" |
| objective_id / key_result_id | FK | columna "OKR Relacionado": Expansión Global, Eficiencia IT… |
| estado | enum(`no_iniciado`,`a_tiempo`,`en_riesgo`,`retrasado`,`completado`,`bloqueado`) | badges A TIEMPO/RETRASADO/EN RIESGO/NO INICIADO + resumen "Completado/Bloqueadas" |
| fecha_limite | date | "Próximas a vencer: 04 esta semana" |
| prioridad | enum | **[INFERENCIA]** — "Críticas para hoy" en dashboard |

#### `Document` — gestión documental del empleado
| Campo | Tipo | Evidencia (perfil → Documentación) |
|-------|------|------------------------------------|
| id | UUID PK | |
| employee_id | FK | |
| tipo | enum(`cv`,`titulo`,`recibo_sueldo`,`otro`) | "Currículum Vitae", "Título Universitario", "Recibos de Sueldo" |
| nombre_archivo | string | |
| formato | enum(`pdf`,`jpg`,`png`) | "(PDF, JPG, PNG)" |
| url | string | |
| fecha_carga | date | "Cargado el 15 Mar, 2024" |

#### `CalendarEvent` — agenda operativa
| Campo | Tipo | Evidencia (dashboard "Calendario de Tareas" + calendario_de_tareas) |
|-------|------|----------------------------------------------------------------------|
| id | UUID PK | |
| titulo | string | "Revisión Mensual OKRs", "Onboarding Nuevos Ingresos" |
| fecha | date | "JUE 12" |
| hora_inicio / hora_fin | time | "14:30 - 16:00" |
| task_id (nullable) | FK → Task | **[INFERENCIA]** vínculo agenda↔tarea |

#### `Notification`
Respaldada por el ícono de notificaciones con badge en TODAS las vistas + "3 NUEVAS" en alertas.
Polimórfica: `{ user_id, tipo, payload_ref, leida, created_at }`.

---

## 3. Mapa de Funcionalidades — Backend Requirements (Endpoints)

> Estrategia: **REST** (ver justificación §6). Prefijo `/api/v1`. Todos requieren JWT salvo `/auth/login`.
> Cada endpoint indica el rol mínimo. La columna "Pantalla" ancla la trazabilidad UI→API.

### 3.1 Auth & Sesión
| Método | Endpoint | Rol | Pantalla / Evidencia |
|--------|----------|-----|----------------------|
| POST | `/auth/login` | público | "Cerrar Sesión" implica login |
| POST | `/auth/logout` | auth | sidebar |
| GET | `/auth/me` | auth | avatar + rol en topbar |

### 3.2 Empleados
| Método | Endpoint | Rol | Pantalla |
|--------|----------|-----|----------|
| GET | `/employees?area=&supervisor=&estado=&search=&page=` | rrhh, supervisor | lista_de_empleados (filtros Área/Supervisor, paginación "1-10 de 124") |
| POST | `/employees` | rrhh | botón "Añadir Empleado" |
| GET | `/employees/:id` | auth | perfil_de_empleado |
| PATCH | `/employees/:id` | rrhh | "Editar Perfil" |
| GET | `/employees/:id/attendance?month=` | auth | tab Marcaciones / detalle_asistencia |
| GET | `/employees/:id/permissions` | auth | tab Permisos |
| GET | `/employees/:id/okrs` | auth | tab OKRs |
| GET | `/employees/:id/documents` | rrhh, dueño | sección Documentación |
| POST | `/employees/:id/documents` | rrhh, dueño | dropzone "arrastra archivos (PDF/JPG/PNG)" |
| DELETE | `/employees/:id/documents/:docId` | rrhh | ícono delete |
| GET | `/employees/:id/leave-balance` | auth | "Resumen de Saldo" |

### 3.3 Organigrama
| Método | Endpoint | Rol | Pantalla |
|--------|----------|-----|----------|
| GET | `/org-chart?area=` | auth | organigrama_interactivo (filtro por área) |
| GET | `/areas` | auth | selects de filtros |
| GET | `/employees/:id/dossier` | rrhh | "Ver Expediente Completo" |

### 3.4 Asistencia + Horarios  *(MS-2)*
| Método | Endpoint | Rol | Pantalla |
|--------|----------|-----|----------|
| GET | `/schedules/employee/:id` | rrhh, supervisor | *Horarios* (sin pantalla; turno vigente del empleado) |
| POST | `/schedules` | rrhh | *Horarios* — alta/asignación de turno **[INFERENCIA — P-5]** |
| PATCH | `/schedules/:id` | rrhh | *Horarios* — editar turno/tolerancia |
| POST | `/attendance/check-in` | asesor | botón "Marcar Entrada" |
| POST | `/attendance/check-out` | asesor | botón "Marcar Salida" |
| GET | `/attendance/me/today` | asesor | reloj + "Fuera de turno" |
| GET | `/attendance/me?range=week\|month` | asesor | "Esta semana" / "Métricas del Mes" (puntualidad, hs extra) |
| GET | `/attendance/team?date=&week=` | supervisor | asistencia_del_equipo (refresco 30s) |
| GET | `/attendance/team/summary?date=` | supervisor | "Resumen del día": total/presentes/ausentes/con permiso |
| POST | `/attendance/:id/manual` | rrhh | "CARGAR SALIDA MANUAL" / "GUARDAR Y VALIDAR" |
| GET | `/attendance/alerts?tipo=&estado=` | supervisor, rrhh | alertas_de_irregularidades |
| POST | `/attendance/alerts/:id/review` | supervisor, rrhh | "MARCAR COMO REVISADO" |
| POST | `/attendance/alerts/:id/request-justification` | supervisor | "SOLICITAR JUSTIFICACIÓN" |
| GET | `/reports/attendance/monthly?month=&area=` | rrhh | reporte_mensual_de_asistencia_rrhh |
| GET | `/reports/attendance/export?format=pdf\|csv` | rrhh | botones "Exportar" / "REPORTE PDF" |

### 3.5 Permisos
| Método | Endpoint | Rol | Pantalla |
|--------|----------|-----|----------|
| GET | `/permissions/types` | asesor | select "Motivo del Permiso" |
| POST | `/permissions` | asesor | "Enviar Solicitud" |
| GET | `/permissions?estado=pendiente&search=&page=` | supervisor | aprobacion_permisos ("4 de 12 pendientes") |
| GET | `/permissions/:id` | auth | detalle |
| POST | `/permissions/:id/approve` | supervisor | botón ✓ `handleAction('approve')` |
| POST | `/permissions/:id/reject` | supervisor | botón ✗ `handleAction('reject')` (requiere motivo) |
| GET | `/permissions/me` | asesor | "Últimas Solicitudes" |
| GET | `/reports/permissions?range=&area=` | rrhh | reporte_de_rrhh_permisos |
| GET | `/permissions/coverage-alerts?date=` | supervisor | "Alertas de Cobertura: 15% ausentismo" |

### 3.6 OKRs + Tareas  *(MS-4 — Tareas vive dentro de OKRs)*
| Método | Endpoint | Rol | Pantalla |
|--------|----------|-----|----------|
| GET | `/objectives?period=&area=&owner=` | auth | check_in / vista_direccion |
| POST | `/objectives` | supervisor, direccion | **[INFERENCIA]** alta de OKR (FAB "+") |
| GET | `/objectives/:id` | auth | |
| GET | `/objectives/:id/key-results` | auth | tab OKRs del perfil |
| POST | `/objectives/:id/check-ins` | asesor | "Enviar Check-in" |
| PATCH | `/check-ins/:id` (draft) | asesor | "Guardar Borrador" |
| GET | `/okrs/dashboard?period=` | supervisor, direccion | "Estado del Equipo: 3/4 en verde", "Tasa de Completitud" |
| GET | `/tasks?assignee=&objective=&estado=&page=` | auth | tareas_por_okr (filtros Empleado/OKR) |
| POST | `/tasks` | auth | "Nueva Tarea" / FAB |
| PATCH | `/tasks/:id` | auth, assignee | cambio de estado |
| GET | `/tasks/summary` | auth | "Completado 12/18 · Próximas a vencer 04 · Bloqueadas 02" |
| GET | `/calendar?from=&to=` | auth | calendario_de_tareas / widget dashboard |
| POST | `/calendar` | auth | alta de evento |

### 3.7 Dashboard / Analytics + Productividad  *(MS-5 — solo lectura, agregaciones)*
> Este MS **no posee tablas propias**: consume datos de Asistencia, Permisos, OKRs y Empleados (vía
> API o réplicas de lectura) y los agrega. Incluye el Dashboard operativo y el Panel de Productividad.

| Método | Endpoint | Rol | Pantalla |
|--------|----------|-----|----------|
| GET | `/dashboard/summary` | supervisor | KPIs: Asistencia Hoy 28/32, OKRs 74.2%, Tareas Pendientes 12, Solicitudes 8 |
| GET | `/dashboard/strategic-okrs` | supervisor | "Progreso de Objetivos Estratégicos" |
| GET | `/dashboard/attendance-alerts` | supervisor | "Alertas de Asistencia · 3 NUEVAS" |
| GET | `/analytics/productivity?area=&period=` | supervisor, rrhh, direccion | panel_de_productividad — KPIs (Puntualidad 94.2%, Permisos 28, Cumplimiento OKRs 82.1%) |
| GET | `/analytics/productivity/by-department` | supervisor, rrhh, direccion | tabla "Detalle de Departamentos" (puntualidad/asistencia/OKRs/estado) |
| GET | `/analytics/export?format=pdf\|csv` | rrhh, direccion | botón "Exportar Reporte" |
| GET | `/notifications` / `POST /notifications/:id/read` | auth | ícono campana en topbar |

---

## 4. Flujos de Usuario y Reglas de Negocio (derivadas del HTML)

### 4.1 Fichaje de asistencia
- **RN-A1.** Botón único conmutable: estado inicial "Marcar Entrada" → tras fichar pasa a "Marcar
  Salida" (`togglePunchState`). Implica **máquina de estados por día**: `fuera_de_turno → en_turno → cerrado`.
- **RN-A2.** El timestamp lo **genera el servidor** ("Generado por el sistema", ícono candado) → el
  cliente NUNCA envía la hora; se sella en backend (anti-fraude).
- **RN-A3.** Cada marca tiene **fuente**: `APP`, `MANUAL RRHH`, `Biométrico`. Solo RRHH puede crear
  marcas `MANUAL RRHH`, y requieren **justificación** (texto obligatorio).
- **RN-A4.** El total de horas se **calcula** (no se ingresa): salida − entrada.
- **RN-A5.** Estados del registro: `Completo`, `Sin salida` (entrada sin salida), `Permiso`,
  `Ausente` (sin marcas), `Tarde` **[INFERENCIA del KPI puntualidad 94%]**.
- **RN-A6.** Refresco del tablero de equipo: cada 30s (puede ser polling o WebSocket — §6).

### 4.2 Detección de irregularidades (motor de alertas)
- **RN-AL1.** Tres reglas generadoras de alerta:
  1. **Entrada sin salida** al cierre del día → acción: cargar salida manual o marcar revisado.
  2. **Ausencia sin permiso** (no hay marcas y no hay permiso aprobado para esa fecha) → acción:
     solicitar justificación o registrar permiso extemporáneo.
  3. **Marcación manual pendiente** de validación → acción: guardar y validar.
- **RN-AL2.** "Segunda incidencia en el mes" → el sistema **cuenta reincidencias** por empleado/mes.
- **RN-AL3.** "Retraso recurrente (+15 min) en los últimos 3 días" → regla de **tolerancia de 15 min**
  y ventana de 3 días laborales (dashboard).

### 4.3 Solicitud y aprobación de permisos
- **RN-P1.** Tipos válidos (select): Cita Médica, Asuntos Personales, Emergencia Familiar,
  Examen/Estudio, Otro. Las tablas añaden: Trámite Legal, Fuerza Mayor, Asunto Familiar, Vacaciones
  → el catálogo de tipos debe ser **tabla parametrizable**, no enum hardcodeado.
- **RN-P2.** **Recuperación de horas:** una solicitud puede incluir `fecha_recuperacion` + `horas`.
  El supervisor ve el **% recuperado** ("60% Recuperado") → tracking de cumplimiento posterior.
- **RN-P3.** **Auto-aprobación:** "solicitudes con ≥48h de antelación se aprueban automáticamente por
  el sistema de flujos". → regla temporal: si `fecha_solicitada − now ≥ 48h` ⇒ candidata a auto-aprobar.
- **RN-P4.** Estados: `pendiente → aprobado | rechazado`. El **rechazo exige motivo** ("Falta Justificativo").
- **RN-P5.** **Validación de saldo:** no se puede consumir más que `dias_disponibles` (Resumen de Saldo).
- **RN-P6.** Un permiso aprobado **impacta el registro de asistencia** de esa fecha (estado "Permiso").

### 4.4 OKRs y check-ins
- **RN-O1.** Jerarquía: `Area/Owner → Objective → KeyResult`. El check-in es **semanal** y por período
  (Q2 2026 / Ciclo Abril–Junio).
- **RN-O2.** Salud por umbral de progreso (derivado del JS del slider): `<50%` = En Riesgo (rojo),
  `50–74%` = Precaución (ámbar), `≥75%` = Saludable (verde). **Confirmar umbrales** — §8 P-3.
- **RN-O3.** Check-in tiene estado `borrador` (Guardar) vs `enviado` (Enviar) → solo "enviado" computa.
- **RN-O4.** Tasa de completitud del equipo = objetivos en verde / total ("3 de 4 en verde").

### 4.5 Tareas
- **RN-T1.** Toda tarea se asocia a **un OKR/KR** y a **un responsable**.
- **RN-T2.** Estados: No iniciado, A tiempo, En riesgo, Retrasado, (Completado, Bloqueado en resumen).
- **RN-T3.** "Próximas a vencer esta semana" y "Bloqueadas" son **vistas derivadas** de `fecha_limite`/`estado`.

### 4.6 Empleados y documentos
- **RN-E1.** Empleado pertenece a **un área** y tiene **un supervisor** (self-FK) → habilita organigrama.
- **RN-E2.** Documentos restringidos por formato (PDF/JPG/PNG) y por rol (RRHH o el propio dueño).
- **RN-E3.** Modalidad y estado son atributos filtrables; "Inactivo" no se borra (soft-delete).

---

## 5. Alcance: MVP (Must-have) vs Iteraciones (Nice-to-have)

### 5.1 MVP — Must-have (respaldado por pantallas funcionales completas)
> **Orden de implementación:** la **Auth + RBAC se difiere a la etapa final** de este primer desarrollo
> para no frenar la construcción de los módulos de negocio. Durante el desarrollo el gateway corre con
> `GATEWAY_AUTH_ENABLED=false` y los servicios sin seguridad; los roles por endpoint (§1.3) se activan
> al final como guards (cambio aditivo).

1. **Auth + RBAC** (4 roles) — *se construye al final (ver nota arriba)*.
2. **MS-1 Empleados:** CRUD + perfil + saldo + documentos + organigrama (lectura).
3. **MS-2 Asistencia + Horarios:** check-in/out con sello de servidor, historial, vista de equipo,
   marcación manual, **definición de turno/horario** (base del cálculo de jornada) y motor de las
   3 alertas de irregularidad.
4. **MS-3 Permisos:** alta, flujo aprobar/rechazar, saldo, recuperación de horas.
5. **MS-4 OKRs + Tareas:** modelo Objective/KeyResult/CheckIn, check-in semanal, tablero de tareas, calendario.
6. **MS-5 Dashboard / Analytics + Productividad:** KPIs agregados y panel de productividad por área.
7. **Notificaciones** (al menos in-app).

### 5.2 Nice-to-have / Iteraciones futuras
- Auto-aprobación por motor de reglas ("sistema de flujos") — RN-P3.
- Exportación PDF/CSV de reportes (hoy son botones sin endpoint claro).
- Tiempo real vía WebSocket (vs polling 30s).
- Búsqueda global ("Buscar en la plataforma…").
- Integración con **biométrico** (fuente de marca citada pero no especificada).
- Módulos del sidebar sin pantalla aún fuera de alcance: **Recursos, Flujos, Cursos**
  (Horarios ya se incorpora a MS-2).
- Multi-idioma (selector "ESPAÑOL" en organigrama).

---

## 6. Stack Tecnológico Sugerido (justificado)

| Capa | Recomendación | Justificación según el contexto |
|------|---------------|----------------------------------|
| **Runtime** | **Node.js 20 LTS + TypeScript** | Solicitado por el cliente; TS aporta tipado fuerte a un dominio con muchos enums/estados. El repo `LaborAR` ya es JS/Node. |
| **Framework API** | **NestJS** (un servicio por MS) | Impone **Clean Architecture / SOLID** por diseño (módulos, providers, DI, guards). Cada microservicio (§1.4) es una app NestJS independiente. Comunicación entre MS vía REST/HTTP o eventos. |
| **API Gateway** | **NestJS Gateway / BFF** | Punto único de entrada para el front; enruta a los 5 MS, centraliza autenticación y rate-limiting. |
| **Mensajería entre MS** | **RabbitMQ / NATS** *(o eventos sobre Redis)* | Eventos de dominio asíncronos: p. ej. "permiso aprobado" → Asistencia marca el día; "fichaje cerrado" → Analytics recalcula KPIs. |
| **Base de datos** | **PostgreSQL 16** | Datos altamente relacionales (FKs, jerarquías self-referencing en Employee/Area), necesidad de integridad transaccional (aprobaciones, saldos), agregaciones para reportes/KPIs. `JSONB` para payloads de notificaciones. |
| **ORM** | **Prisma** (o TypeORM) | Migraciones versionadas, tipos generados, buena DX. |
| **Auth** | **JWT (access + refresh)** + bcrypt/argon2 | Stateless, encaja con SPA. Guards por rol en NestJS. |
| **Validación** | **Zod / class-validator** | Validar todos los inputs (fechas, CUIL, horas, enums). |
| **Archivos** | **S3-compatible** (AWS S3 / MinIO) | Documentos de empleados; no guardar binarios en DB. |
| **Jobs / reglas** | **BullMQ + Redis** | Motor de alertas (cierre diario), auto-aprobación 48h, cómputo de KPIs, recordatorios. |
| **Tiempo real** | **WebSocket (Socket.IO)** *(fase 2)* | Para el refresco de "asistencia del equipo" y notificaciones. MVP puede usar polling. |
| **Cache** | **Redis** | KPIs del dashboard y resúmenes (lectura intensiva). |
| **Testing** | **Jest + Supertest** | Unit + e2e por módulo. |
| **Infra** | **Docker + Postgres + Redis** | Reproducibilidad; ya hay `node_modules`/`package.json` en LaborAR. |

### 6.1 ¿REST o GraphQL?
**REST.** Las vistas son **pantallas con recursos bien delimitados** (CRUD de empleados, acciones de
estado en permisos/asistencia) y operaciones tipo comando (`approve`, `check-in`). No hay
sobre-fetching complejo ni grafos profundos que justifiquen GraphQL. REST + endpoints de agregación
para el dashboard cubre todo con menor complejidad operativa.

### 6.2 Organización en microservicios (Clean Architecture / SOLID)
Cada microservicio es un repo/app NestJS independiente, con **su propia base de datos** (database-per-service),
y por dentro respeta la misma estructura por capas.

```
laborar/
  services/
    gateway/                   # API Gateway / BFF (enruta + auth + rate-limit)
    identity/                  # Auth, User, Role, JWT            (transversal)
    employees/      (MS-1)     # Employee, Area/SubArea, Document, Organigrama
    attendance/     (MS-2)     # AttendanceRecord, AttendanceAlert, WorkSchedule/Shift (Horarios)
    permissions/    (MS-3)     # PermissionRequest, LeaveBalance, recuperación de horas
    okrs/           (MS-4)     # Objective, KeyResult, CheckIn, Task, CalendarEvent
    analytics/      (MS-5)     # Dashboard, Productividad, KPIs  (solo lectura, sin tablas propias)
    notifications/             # Notification                     (transversal)

  <dentro de cada servicio>:
    domain/         # entidades + reglas de negocio puras (sin framework)
    application/    # casos de uso (ApprovePermission, RegisterCheckIn, GenerateAlerts...)
    infrastructure/ # repos Prisma, adaptadores S3, publishers/consumers de eventos
    interface/      # controllers REST, DTOs, guards
  shared/ (lib)     # contratos de eventos, errores, paginación, value-objects (Cuil, HourRange)
```

- **Límites de datos:** MS-5 Analytics **no tiene tablas**; lee de los otros MS (API o réplica de lectura).
  El resto posee sus propias tablas; las referencias entre contextos se hacen por **`employee_id`**
  (el `Employee` de MS-1 es la identidad maestra compartida).
- **Consistencia entre MS:** vía **eventos de dominio** (ej. `PermissionApproved` → MS-2 actualiza el
  registro de asistencia del día). Evitar FKs cruzadas entre bases de microservicios.
- **SRP:** un caso de uso = una clase (`ApprovePermissionUseCase`).
- **DIP:** los casos de uso dependen de interfaces de repositorio, no de Prisma.
- **OCP:** el catálogo de tipos de permiso y las reglas de alerta son **estrategias** extensibles.

> **Nota pragmática:** si el equipo es chico, se puede arrancar como **monolito modular** (los mismos
> 5 módulos en un solo NestJS con una sola DB) y extraer cada microservicio cuando el volumen lo exija.
> Los límites de dominio aquí definidos se mantienen idénticos en ambos caminos.

---

## 7. Consideraciones de Seguridad y Escalabilidad (Día 1)

### 7.1 Seguridad
- **Autenticación:** JWT con refresh rotativo; expiración corta del access token; hashing argon2id.
- **Autorización (RBAC):** guard por rol en cada endpoint (tabla §3). Regla de **ownership**: un asesor
  solo accede a SUS marcas/permisos/OKRs; supervisor solo a su equipo (filtrar por `supervisor_id`).
- **Sello de servidor en fichaje (RN-A2):** nunca confiar en hora/identidad del cliente.
- **Validación de entrada:** todos los DTOs validados (CUIL/DNI con formato AR, rangos horarios,
  enums cerrados, fechas coherentes `recuperacion ≥ solicitada`).
- **Auditoría:** log inmutable de acciones sensibles (aprobaciones, marcas manuales, borrado de
  documentos) → quién, qué, cuándo. La UI ya muestra "MANUAL RRHH" y autores → el dato debe persistir.
- **Documentos:** URLs **firmadas y expirables** (no públicas); validar MIME real, límite de tamaño,
  antivirus en upload.
- **Datos personales (PII):** DNI/CUIL/teléfono → cifrado en reposo, control de acceso estricto,
  cumplimiento Ley 25.326 (Protección de Datos Personales, Argentina).
- **Hardening:** rate-limiting en login, Helmet/CORS, protección contra IDOR (validar pertenencia por ID).

### 7.2 Escalabilidad
- **Índices** en FKs y columnas de filtro: `employee(area_id, supervisor_id, estado)`,
  `attendance(employee_id, fecha)`, `permission(estado, employee_id)`, `task(assignee_id, objective_id, estado)`.
- **Paginación obligatoria** (las tablas ya pagina: "1-10 de 124", "4 de 12"). Cursor o offset.
- **Dashboard cacheado** (Redis, TTL corto) — son lecturas costosas y muy concurridas.
- **Estados calculados** (presente/ausente, % progreso, alertas) → materializar vía jobs nocturnos +
  recálculo incremental, no calcular en cada request.
- **Cierre diario** (job) que genera `AttendanceAlert` y consolida ausencias.
- **Desacople de notificaciones y reportes pesados** a colas (BullMQ).
- **Manejo de errores uniforme:** envelope `{ error: { code, message, details } }`, códigos HTTP
  correctos, sin filtrar stack traces; correlation-id por request para trazabilidad.

---

## 8. Gap Analysis y Preguntas de Diseño

> Información lógica/técnica **ausente o ambigua** en el diseño actual que un desarrollador necesita
> resuelta antes de modelar definitivamente la DB y la API.

**P-1 — Inconsistencia de áreas.** El directorio lista *Tecnología, RRHH, Operaciones, Diseño UX/UI*
mientras el organigrama lista *Marketing, RRHH, Bienestar Académico, Tecnología*. ¿Cuál es el
catálogo real de áreas? ¿La organización es una empresa de software o una institución educativa
(aparecen "Cursos", "Bienestar Académico", "Soporte/Seguimiento Académico")?

**P-2 — No hay pantalla de Login/registro/recuperación.** Se infiere por "Cerrar Sesión". ¿Auth propia,
SSO corporativo, o ambos? ¿Auto-registro o alta solo por RRHH?

**P-3 — Umbrales de salud de OKR.** El JS sugiere <50 / 50–74 / ≥75. ¿Son los umbrales de negocio
definitivos? ¿Quién define "En Riesgo"?

**P-4 — Cálculo de progreso OKR.** ¿El progreso del Objective se ingresa manualmente (slider del
check-in) o se **agrega automáticamente** desde los KRs? Hoy hay ambas representaciones.

**P-5 — Regla de "Tarde" y jornada estándar.** Se ve "Puntualidad 94%" y "tolerancia +15 min", pero el
diseño no detalla el **turno/horario** esperado por empleado. → Se modeló la entidad `WorkSchedule`
en MS-2 (§2.2) como base, pero **falta confirmar con el cliente** los atributos reales: ¿turnos fijos
o rotativos? ¿por empleado, por área o por institución? ¿feriados/excepciones? Esto define el cálculo
de tarde/ausente/horas extra.

**P-6 — Auto-aprobación de permisos (48h).** ¿Qué tipos auto-aprueban y cuáles siempre requieren
supervisor? ¿Qué pasa si no hay saldo? ¿Quién es el aprobador cuando el solicitante es supervisor?

**P-7 — Adjuntos en permisos.** El rechazo "Falta Justificativo" sugiere que algunos permisos exigen
adjunto. ¿Es obligatorio por tipo (p. ej., licencia médica)?

**P-8 — Recuperación de horas.** ¿Cómo se valida que las horas se recuperaron realmente (el "% recuperado")?
¿Se cruza contra fichajes futuros?

**P-9 — Módulos sin diseño:** Horarios, Recursos, Flujos, Cursos están en el menú pero no tienen
pantalla. ¿Entran en este alcance o son roadmap? ("Flujos" probablemente sea el motor de auto-aprobación).

**P-10 — Multi-tenant / multi-sede.** Aparecen "Madrid Office" (organigrama) y "Buenos Aires, AR"
(perfil). ¿El sistema es multi-sede / multi-país? Impacta zonas horarias del fichaje y feriados.

**P-11 — Tiempo real.** "Actualización automática cada 30s" → ¿polling aceptable para MVP o se requiere
WebSocket desde el día 1?

**P-12 — Período/ciclo de OKR.** ¿Trimestral fijo (Q1–Q4) o ciclos configurables ("Ciclo Abril–Junio")?

### 8.1 Preguntas específicas del RBAC (§1.3)
| # | Pregunta | Bloqueante |
|---|----------|:--:|
| **P-6** | ¿RRHH aprueba permisos o solo el supervisor? ¿Quién aprueba el permiso de un supervisor? | 🔴 Sí |
| **P-13** | ¿Existe un rol `admin`/IT separado de `rrhh` (gestión de usuarios y roles)? | 🟡 |
| **P-14** | ¿El asesor edita su propio perfil? ¿Qué campos? | 🟡 |
| **P-15** | ¿El asesor sube sus propios documentos o solo RRHH? | 🟡 |
| **P-16** | ¿Dirección ficha asistencia (es también empleado operativo)? | 🟢 |
| **P-17** | ¿Quién crea/asigna OKRs: supervisor, dirección o ambos? | 🟡 |
| **P-18** | ¿El asesor crea tareas propias o solo recibe asignadas? | 🟢 |
| **P-19** | ¿El asesor ve algún dashboard agregado o solo su home operativa? | 🟢 |
| **P-20** | "Equipo" del supervisor: ¿subordinados directos o toda la rama del organigrama? | 🔴 Sí |

🔴 bloqueante para implementar guards · 🟡 afecta alcance · 🟢 menor

---

## 9. Resumen Ejecutivo (TL;DR para el equipo de backend)
- Construir una API **REST** sobre **NestJS + TypeScript + PostgreSQL (Prisma)**, descompuesta en
  **5 microservicios** (§1.4) — Empleados, Asistencia+Horarios, Permisos, OKRs+Tareas, Dashboard/Analytics —
  + transversales (Identity, Notifications), con **RBAC de 4 roles** y **ownership** estricto.
- **14 entidades núcleo** (§2). Empezar por: `User`, `Employee`, `Area`, `AttendanceRecord`,
  `WorkSchedule`, `PermissionRequest`, `Objective/KeyResult/CheckIn`, `Task`, `Document`.
- **Reglas críticas que no pueden faltar en el MVP:** sello de servidor en fichaje, RBAC+ownership,
  flujo de aprobación de permisos con validación de saldo, motor de 3 alertas, check-in semanal de OKR.
- **Bloqueantes antes de codear el esquema final:** resolver P-1 (áreas), P-5 (definición de turno) y
  P-4 (cálculo de progreso OKR). El resto puede avanzar con defaults documentados.

*Fin del blueprint.*

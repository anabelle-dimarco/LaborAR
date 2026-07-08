# Decisiones Frontend-Backend

Registro vivo de decisiones de diseño y dudas que involucran acuerdo entre front y back, o
decisiones de negocio pendientes de confirmar. Se va completando a medida que avanzamos.

**Convención:** ✅ Decidido · ❓ Abierto / a charlar · 🔧 Decidido pero "fácil de cambiar" (provisional)

---

## General
- ✅ **Autenticación / RBAC** se implementa en la **etapa final** del primer desarrollo. Durante el
  desarrollo el gateway corre sin auth (`GATEWAY_AUTH_ENABLED=false`). Roles por endpoint ya
  documentados en el blueprint §1.3 → se activan como guards (cambio aditivo).
- 🔧 **Identidad en endpoints "propios" sin auth:** mientras no exista el Identity service, los
  endpoints que dependen de "quién soy" (ej. fichaje) reciben el `employeeId` por parámetro/body.
  Cuando haya JWT, se tomará del token y se quitará el parámetro.
- 🔧 **Comunicación entre microservicios = llamadas REST (síncronas) en TODO el sistema, por ahora.**
  Ej.: MS-3 aprueba un permiso → llama por REST a MS-2 para marcar el día `AUSENTE_JUST`.
  **Posibilidad futura:** migrar a un **bus de eventos real (RabbitMQ)** a nivel de todo el sistema para
  desacoplar y ganar resiliencia (si un MS está caído, el evento espera). Se evaluará cuando el volumen
  o la resiliencia lo justifiquen.

---

## MS-2 · Asistencia + Horarios

### ✅ Decididas
- **Estado `AusenteJust`** (ausente justificado) — reemplaza a "Permiso". Es el día no trabajado pero
  cubierto por un permiso/licencia aprobado (vendrá de MS-3). Nombre más representativo.
- **Tolerancia de tardanza: 30 min por default** (configurable por empleado en el WorkSchedule).
  "Tarde" = fichaje de entrada posterior a la hora pactada + tolerancia.
- **Breaks = entidad aparte (`AttendanceBreak`)**. Los marca **el empleado** (inicio/fin).
  **Sin límite de cantidad** (comida + trámites u otros). Todo break se **descuenta** de la jornada.
- **WorkSchedule por empleado** (no por área ni institución).
- **WorkSchedule mensual**: los feriados y días no laborables se cargan como **datos del mes**
  (no hay motor global de feriados por país). Esto resuelve el multi-sede/multi-país sin lógica especial.
- **Jornada flexible por día**: cada día laborable puede tener su propia hora de entrada/salida.
  El empleado cumple **horas semanales según su contrato** (ej. 24, 32, 40h), que pueden variar entre
  empleados de la misma área.
- **Tiempo real del tablero de equipo** (el "actualización cada 30s" de la UI) = decisión del **front**
  (polling vs WebSocket). El backend solo expone un `GET /attendance/team` rápido.
- **Feriados globales por país** y calendarios centralizados: fuera del MVP.

### 🔧 Provisionales (fáciles de cambiar)
- **Carga del WorkSchedule la hace RRHH.** Debe quedar fácil de reasignar si el proceso cambia (ej. que
  lo cargue el supervisor, o se genere automático desde un patrón).
- **Jornada flexible.** Hoy se modela flexible (horas por día). Si más adelante se define una **jornada
  rígida institucional**, el usuario avisará y se ajusta.

### ✅ Resueltas (2026-07-03)
- **Zona horaria vive en MS-1 (empleado).** Se agrega al empleado su **país** y su **zona horaria**.
  La zona horaria se deriva del país con un **mapa hardcodeado País→FranjaHoraria** (LATAM), con
  posibilidad de override. MS-2 leerá la zona del empleado para comparar el fichaje (UTC) contra la
  hora pactada (local).
- **Horas semanales y datos de contrato viven en MS-1** (van de la mano con el contrato firmado). Se
  agrega al empleado `horasSemanales`.
- **`Turno` (mañana/tarde/completa) = plantilla**: precarga las horas del día en el WorkSchedule (MS-2);
  RRHH puede ajustar después. El turno asignado vive en MS-1 (dato de contrato).
- **Horas extra = por encima del objetivo SEMANAL** (no diario). Al ser jornada flexible, las horas se
  totalizan al cierre de la semana.
- **Todos los cálculos (horas extra, cumplimiento/déficit, KPIs) van en MS-5 (Analytics).** MS-2 solo
  **registra** el dato crudo; MS-5 toma recursos de todos los MS y computa.

### 🔧 Provisionales adicionales
- El mapa País→FranjaHoraria arranca **hardcodeado** para LATAM. Si se suman sedes fuera de LATAM o se
  quiere gestionar dinámicamente, se migra a tabla/config.

### ✅ Decisiones de la 2ª mitad (2026-07-03)
- **Vista de equipo:** el endpoint recibe la lista de `employeeIds` por parámetro (temporal, mismo
  criterio que el fichaje). Cuando exista auth, se resolverá por el supervisor del JWT contra MS-1.
- **Reportes / agregaciones NO van en MS-2:** todo cálculo pesado (reportes mensuales, cumplimiento,
  KPIs, export) es responsabilidad de **MS-5 Analytics**, que lee de MS-2. La vista de equipo del día
  (operativa, en vivo) sí queda en MS-2.
- **Motor de alertas:** corre como **job diario** (03:30 UTC, procesa el día anterior) y además se
  puede disparar a mano con `POST /attendance/alerts/run?date=` (para pruebas).
- **3 reglas de alerta:** (1) entrada sin salida y (2) ausencia sin permiso → las genera el motor;
  (3) marcación manual pendiente → se genera al momento de la carga manual de RRHH.

### ✅ Calendario editable (2026-07-06)
- **El WorkSchedule NO es rígido: se puede editar sobre la marcha.** RRHH puede ajustar el calendario
  ya creado (marcar un día no laborable, cambiar horas, poner `LICENCIA`, etc.). Endpoints:
  `PATCH /schedules/{scheduleId}` (tolerancia/zona) y `PUT /schedules/employee/{id}/days/{fecha}`
  (crea/edita un día puntual). Este último es también el que usará MS-3 al aprobar un permiso para
  marcar los días afectados.

---

## MS-1 · Ajustes derivados (atributos de contrato + ubicación en el empleado)
- ✅ Nuevos atributos en `Employee`: **`pais`**, **`zonaHoraria`**, **`horasSemanales`**, **`turno`**.
- ✅ Enum **`Pais`** (LATAM) con su zona horaria default (el "maphash" País→FranjaHoraria).
- ✅ Enum **`Turno`** (MAÑANA / TARDE / COMPLETA) — se usa como plantilla en MS-2.

---

## MS-3 · Permisos

### ✅ Decididas (2026-07-06)
- **Duración del permiso** (la elige el front en el formulario): `HORAS`, `DIA_COMPLETO`, `VARIOS_DIAS`
  (rango `fechaDesde`/`fechaHasta`). Más un flag **`recuperable`** para las "horas a recuperar".
- **Catálogo de tipos = tabla parametrizable** (`PermissionType`), no enum fijo. Config por tipo:
  `consumeDias` / `recuperable` / `requiereAdjunto` / `autoAprobable`.
- **Banco de días de permiso (`LeaveBalance`) = contador de días de PERMISO por empleado por año.**
  Lo **carga RRHH** (setea los días anuales); se **descuenta** al aprobar un permiso día-based con
  `consumeDias=true`. Los permisos recuperables (horas) no tocan el banco. Un solo bucket por ahora.
- **Vacaciones = tipo `VARIOS_DIAS` que NO consume el banco y NO es recuperable.** Solo deja constancia
  de los días que el empleado va a faltar por vacaciones (las vacaciones "dependen de otra cosa", no del
  banco de permisos).
- **Días hábiles (lun–vie):** para **sacar permisos** solo cuentan días hábiles (sáb/dom no cuentan).
  **Excepción:** la **recuperación de horas/días SÍ puede hacerse un fin de semana** (sáb/dom válidos
  para recuperar).
- **No se puede pedir más días de los disponibles** (RN-P5).
- **Auto-aprobación (RN-P3):** diferencia entre la **fecha de emisión** (hoy) y la **fecha solicitada**;
  si es **≥48h** y el tipo es `autoAprobable` → APROBADO directo; si no, PENDIENTE para el supervisor.
- **Aprobador = el supervisor** (por ahora). El rechazo exige motivo.
- **Recuperación de horas:** la registra **el supervisor** con **historial completo** (entidad
  `RecuperacionHoras`): cada evento guarda **qué día y cuántas horas** se recuperaron. La fecha **puede
  ser fin de semana** (recuperar sí se permite sáb/dom). `POST /permissions/{id}/recovery` con
  `{horas, fecha, registradoPorId?}`; la respuesta del permiso incluye la lista `recuperaciones`.
- **Adjunto/justificativo = `Document` en MS-1** (el arrastrable sube a `/employees/{id}/documents`).
  El permiso guarda solo la referencia `adjuntoDocumentId`. **No se agrega un tipo `JUSTIFICATIVO`
  por ahora**: se usan los tipos de documento existentes (todo junto en MS-1); se cambiará más adelante.
- **Reportes de permisos → MS-5 Analytics** (cálculos pesados centralizados).

### ❓ Abiertas (gap heredado)
- **P-6:** ¿quién aprueba el permiso **de un supervisor**? (se define con auth).
- **Mecanismo de fechas/calendario** (feriados): a confirmar — ver charla del 2026-07-06.

---

## MS-4 · OKRs + Tareas

### ✅ Decididas (2026-07-06)
- **Progreso a nivel Objective (Opción A):** el `progreso` (%) vive en el objetivo y se actualiza en el
  check-in (el slider de la UI es por objetivo). Los KeyResults NO agregan progreso al objetivo.
- **Salud por umbral de progreso:** `<50` = EN_RIESGO · `50–74` = PRECAUCION · `≥75` = SALUDABLE.
- **KeyResults = sub-items descriptivos** (título + descripción) con un `%` **informativo opcional** que
  NO afecta al objetivo.
- **Period = entidad** (trimestre/ciclo: nombre "Q2 2026", ciclo "Abril–Junio", fechaInicio, fechaFin).
  Los objetivos referencian un `periodId`.
- **Check-in = reporte semanal por autor:** narrativa (victorias, impedimentos, comentariosGerencia,
  solicitaApoyo) + una lista de avances `{objetivo, progreso}` (CheckInItem = snapshots → historial/
  tendencia). Estados BORRADOR / ENVIADO. Al **Enviar**, cada objetivo actualiza su progreso y se
  recalcula la salud; el **Borrador** solo guarda.
- **Task:** ligada a un OKR (`objectiveId`) + responsable (`assigneeId`); estado (NO_INICIADO, A_TIEMPO,
  EN_RIESGO, RETRASADO, COMPLETADO, BLOQUEADO); prioridad (ALTA/MEDIA/BAJA); fechaLimite.
  `GET /tasks/summary` = conteo operativo liviano en MS-4 (completadas/próximas a vencer/bloqueadas).
- **CalendarEvent en MS-4** (agenda de tareas): titulo, fecha, horaInicio, horaFin, taskId? (link),
  employeeId? (agenda de quién).
- **ownerId = la persona encargada** (empleado). Se valida `ownerId`/`assigneeId` contra MS-1 por REST.
- **Consolidados pesados** (tasa de completitud global, vista de dirección) → **MS-5 Analytics**.

---

## Seguridad / Auth (Identity + RBAC) — 2026-07-07

Etapa final del primer desarrollo. Decisiones confirmadas por el usuario:

- **JWT firmado con RS256** (asimétrico). El par de claves RSA vive en el Identity service
  (`resources/keys/{private,public}.pem`, kid `laborar-key-1`); la pública se publica en
  `GET /oauth2/jwks`. (El usuario eligió RS256 por sobre HS256.)
- **RBAC en CADA microservicio** (no solo en el gateway) = **defensa en profundidad**: cada MS es
  un *resource server* que valida la firma del token contra el JWKS del Identity y aplica sus propios
  guards. No confía ciegamente en headers ("afinemos los headers").
- **Identity service (:8088, base `laborar_identity`):** entidad `User` (email, passwordHash BCrypt,
  role, employeeId→MS-1, activo). Endpoints: `POST /auth/login`, `POST /auth/refresh`, `GET /auth/me`,
  `POST /auth/users` (crear usuario, solo RRHH/DIRECCION), `GET /oauth2/jwks`. Claims del access token:
  `sub`=userId, `role`, `employeeId`, `email`, `typ`=access/refresh.
- **Seed de usuarios (dev)** mapeados a empleados reales de MS-1 + endpoint para crear usuarios:
  ana.perez=ASESOR, gonzalo.maurino=SUPERVISOR, lucia.gomez=RRHH, direccion=DIRECCION. Pass: `laborar123`.
- **Gateway:** valida el JWT en el borde (resource server reactivo) y reenvía el `Authorization`
  aguas abajo. Público: `/auth/login`, `/auth/refresh`, `/oauth2/jwks`, `/actuator/*`.
- **Limpieza de bodies (RN-A2):** los IDs de identidad salen del token, NUNCA del body:
  - fichaje (check-in/out/break) y "mis" listados → `employeeId` del token.
  - permisos: solicitar → solicitante del token; approve/reject/recovery → aprobador/registrador del token.
  - check-ins de OKR → autor del token.
  - `ownerId` (objetivos) y `assigneeId` (tareas) **se mantienen** en el body: son **asignaciones**
    del supervisor/dirección, no la identidad del actor. Para el asesor se fuerza el alcance a lo propio.
- **RBAC por endpoint:** según la matriz §1.3 del blueprint (`@PreAuthorize` por rol + chequeo de
  ownership 🟦 "propio" para el asesor). **Analytics (MS-5) = solo RRHH/DIRECCION** (reportes globales;
  el supervisor usa las vistas operativas de equipo).
- **Token relay:** en las llamadas REST entre servicios (MS-3→MS-1/2, MS-4→MS-1, MS-5→los 4) se
  reenvía el JWT del usuario, así el servicio destino valida y autoriza con el mismo contexto.
- **Pendiente [P-20]:** el alcance fino "equipo" del supervisor (filtrar por `supervisor_id`) está
  gateado por rol pero el filtrado por rama del organigrama queda a confirmar.

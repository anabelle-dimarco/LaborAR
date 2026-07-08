# LaborAR — Frontend

SPA en **React + Vite + Tailwind**. Consume el backend de microservicios a través del **gateway**
(`http://localhost:8080`). Single-port: en dev, Vite sirve en `:5173` y hace proxy de `/api` al gateway
(mismo origen, sin CORS).

## Requisitos
- Node 18+ (probado con 24)
- El backend corriendo (Docker + los 6 servicios). El login pega a `/api/v1/auth/login`.

## Uso
```bash
npm install
npm run dev        # http://localhost:5173
```
Para apuntar a otro gateway: `VITE_GATEWAY_URL=http://host:puerto npm run dev`.

## Estructura
```
src/
  lib/            # api.js (cliente axios + interceptor JWT), auth.js
  context/        # AuthContext (usuario actual: rol + employeeId)
  routes/         # ProtectedRoute (guards por rol, espejo del @PreAuthorize)
  components/     # layout (Sidebar/Topbar/Shell) + ui reutilizable
  features/       # una carpeta por microservicio (auth, employees, ...)
```

## Usuarios de prueba (dev) — contraseña `laborar123`
| Email | Rol |
|-------|-----|
| ana.perez@laborar.com | Asesor |
| gonzalo.maurino@laborar.com | Supervisor |
| lucia.gomez@laborar.com | RR.HH. |
| direccion@laborar.com | Dirección |

## Estado
- ✅ Login (flujo JWT), sesión, guards por rol, layout.
- ✅ Empleados: Lista conectada a MS-1 (filtros, paginación).
- ⏳ Resto de pantallas (asistencia, permisos, okrs, reportes): placeholders, se conectan igual que Empleados.

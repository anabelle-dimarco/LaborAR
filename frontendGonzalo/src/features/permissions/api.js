import { api } from '../../lib/api'

// Llamadas al MS-3 Permisos (vía gateway). El solicitante sale del token. Capa: feature/api.

// GET /permissions/types → catálogo para el select
export const getTypes = () => api.get('/permissions/types').then((r) => r.data)

// GET /permissions/me?page=&size= → mis solicitudes (empleado del token)
export const getMyPermissions = (page = 0, size = 10) =>
  api.get('/permissions/me', { params: { page, size } }).then((r) => r.data)

// POST /permissions → solicitar (employeeId NO se manda, sale del token)
export const requestPermission = (body) => api.post('/permissions', body).then((r) => r.data)

// GET /permissions/employee/{id}/balance?anio= → banco de días
export const getBalance = (employeeId, anio) =>
  api.get(`/permissions/employee/${employeeId}/balance`, { params: { anio } }).then((r) => r.data)

// --- Bandeja de aprobación (supervisor/RRHH) ---

// GET /permissions?estado=&search=&page=&size= → bandeja de solicitudes
export const getInbox = ({ estado, search, page = 0, size = 20 }) =>
  api.get('/permissions', { params: { estado: estado || undefined, search: search || undefined, page, size } })
    .then((r) => r.data)

// POST /permissions/{id}/approve → aprobar (aprobador del token)
export const approvePermission = (id) => api.post(`/permissions/${id}/approve`).then((r) => r.data)

// POST /permissions/{id}/reject → rechazar con motivo
export const rejectPermission = (id, motivo) =>
  api.post(`/permissions/${id}/reject`, { motivo }).then((r) => r.data)

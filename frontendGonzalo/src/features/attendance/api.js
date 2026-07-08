import { api } from '../../lib/api'

// Llamadas al MS-2 Asistencia (vía gateway). El empleado sale del token (RN-A2), no se manda. Capa: feature/api.

// GET /attendance/me/today → registro de hoy (o estado SIN_MARCAR si aún no fichó)
export async function getToday() {
  const { data } = await api.get('/attendance/me/today')
  return data
}

// GET /attendance/me?page=&size= → historial propio paginado
export async function getHistory(page = 0, size = 7) {
  const { data } = await api.get('/attendance/me', { params: { page, size } })
  return data
}

export const checkIn = () => api.post('/attendance/check-in').then((r) => r.data)
export const checkOut = () => api.post('/attendance/check-out').then((r) => r.data)
export const breakStart = (tipo) => api.post('/attendance/break/start', tipo ? { tipo } : {}).then((r) => r.data)
export const breakEnd = () => api.post('/attendance/break/end').then((r) => r.data)

// --- Vistas de equipo / alertas (supervisor/RRHH/dirección) ---

// GET /attendance/team?date=&employeeIds=... → estado del día por miembro del equipo
export const getTeam = (date, ids) =>
  api.get('/attendance/team', { params: { date, employeeIds: ids.join(',') } }).then((r) => r.data)

// GET /attendance/team/summary?date=&employeeIds=... → conteo del día
export const getTeamSummary = (date, ids) =>
  api.get('/attendance/team/summary', { params: { date, employeeIds: ids.join(',') } }).then((r) => r.data)

// GET /attendance/alerts?tipo=&estado= → alertas de irregularidad
export const getAlerts = ({ tipo, estado } = {}) =>
  api.get('/attendance/alerts', { params: { tipo: tipo || undefined, estado: estado || undefined } }).then((r) => r.data)

export const reviewAlert = (id) => api.post(`/attendance/alerts/${id}/review`).then((r) => r.data)
export const requestJustification = (id) =>
  api.post(`/attendance/alerts/${id}/request-justification`).then((r) => r.data)

import { api } from '../../lib/api'

// Llamadas al MS-5 Analytics (vía gateway, solo RRHH/Dirección). Agregador de reportes. Capa: feature/api.

export const getDashboard = () => api.get('/analytics/dashboard').then((r) => r.data)
export const getHeadcount = () => api.get('/analytics/headcount').then((r) => r.data)
export const getPunctuality = () => api.get('/analytics/attendance/punctuality').then((r) => r.data)
export const getPermissionsReport = () => api.get('/analytics/permissions').then((r) => r.data)
export const getOkrsSummary = () => api.get('/analytics/okrs').then((r) => r.data)

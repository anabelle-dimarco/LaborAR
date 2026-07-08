import { api } from '../../lib/api'

// Llamadas al MS-4 OKRs + Tareas (vía gateway). El asesor queda acotado a lo suyo por el backend
// (owner/assignee = token). El autor del check-in sale del token. Capa: feature/api.

// GET /objectives?page=&size= → mis objetivos (con sus key results embebidos)
export const listObjectives = (page = 0, size = 20) =>
  api.get('/objectives', { params: { page, size } }).then((r) => r.data)

// POST /check-ins → check-in semanal. Si estado=ENVIADO aplica el progreso a los objetivos.
export const createCheckIn = (body) => api.post('/check-ins', body).then((r) => r.data)

// GET /check-ins → mis check-ins (autor del token)
export const listCheckIns = (page = 0, size = 10) =>
  api.get('/check-ins', { params: { page, size } }).then((r) => r.data)

// GET /tasks?page=&size= → mis tareas (assignee = token para el asesor)
export const listTasks = (page = 0, size = 50) =>
  api.get('/tasks', { params: { page, size } }).then((r) => r.data)

// PATCH /tasks/{id} → actualiza (p. ej. el estado)
export const updateTask = (id, body) => api.patch(`/tasks/${id}`, body).then((r) => r.data)

// GET /tasks/summary → conteo operativo
export const getTaskSummary = () => api.get('/tasks/summary').then((r) => r.data)

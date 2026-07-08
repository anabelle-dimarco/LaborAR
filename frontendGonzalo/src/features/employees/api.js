import { api } from '../../lib/api'

// Llamadas al MS-1 Empleados (vía gateway). Capa: feature/api.

// GET /employees?area=&supervisor=&estado=&search=&page=&size=  → PageResponse<EmployeeSummary>
export async function listEmployees(params = {}) {
  const { data } = await api.get('/employees', { params })
  return data
}

// GET /employees/{id} → EmployeeResponse (detalle)
export async function getEmployee(id) {
  const { data } = await api.get(`/employees/${id}`)
  return data
}

// GET /areas → List<AreaResponse>
export async function listAreas() {
  const { data } = await api.get('/areas')
  return data
}

// POST /employees → alta (RRHH)
export const createEmployee = (body) => api.post('/employees', body).then((r) => r.data)

// --- Documentos del empleado ---

// GET /employees/{id}/documents → List<DocumentResponse>
export const listDocuments = (employeeId) =>
  api.get(`/employees/${employeeId}/documents`).then((r) => r.data)

// POST multipart {tipo, file} → sube un documento
export const uploadDocument = (employeeId, tipo, file) => {
  const fd = new FormData()
  fd.append('tipo', tipo)
  fd.append('file', file)
  return api.post(`/employees/${employeeId}/documents`, fd).then((r) => r.data)
}

// DELETE /employees/{id}/documents/{docId}
export const deleteDocument = (employeeId, documentId) =>
  api.delete(`/employees/${employeeId}/documents/${documentId}`).then((r) => r.data)

// Descarga con token: trae el blob y dispara la descarga en el navegador.
export async function downloadDocument(employeeId, documentId, nombreArchivo) {
  const res = await api.get(`/employees/${employeeId}/documents/${documentId}/download`, {
    responseType: 'blob',
  })
  const url = URL.createObjectURL(res.data)
  const a = document.createElement('a')
  a.href = url
  a.download = nombreArchivo || 'documento'
  a.click()
  URL.revokeObjectURL(url)
}

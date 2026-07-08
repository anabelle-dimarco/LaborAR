import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import {
  listEmployees,
  getEmployee,
  listAreas,
  createEmployee,
  listDocuments,
  uploadDocument,
  deleteDocument,
} from './api'

// Estado del servidor de Empleados (cache + loading/error) vía React Query. Capa: feature/hooks.

export function useEmployees(params) {
  return useQuery({
    queryKey: ['employees', params],
    queryFn: () => listEmployees(params),
    keepPreviousData: true,
  })
}

export function useEmployee(id) {
  return useQuery({
    queryKey: ['employee', id],
    queryFn: () => getEmployee(id),
    enabled: !!id,
  })
}

export function useAreas() {
  return useQuery({ queryKey: ['areas'], queryFn: listAreas, staleTime: 5 * 60 * 1000 })
}

export function useCreateEmployee() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: createEmployee,
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['employees'] })
      qc.invalidateQueries({ queryKey: ['employee-map'] })
    },
  })
}

export function useDocuments(employeeId) {
  return useQuery({
    queryKey: ['documents', employeeId],
    queryFn: () => listDocuments(employeeId),
    enabled: !!employeeId,
  })
}

export function useUploadDocument(employeeId) {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: ({ tipo, file }) => uploadDocument(employeeId, tipo, file),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['documents', employeeId] }),
  })
}

export function useDeleteDocument(employeeId) {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: (documentId) => deleteDocument(employeeId, documentId),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['documents', employeeId] }),
  })
}

// Mapa { employeeId -> nombreCompleto } para resolver nombres donde otros MS solo devuelven el id.
// Usa el listado paginado (accesible a supervisor/rrhh/dirección).
export function useEmployeeMap() {
  return useQuery({
    queryKey: ['employee-map'],
    queryFn: () => listEmployees({ size: 200 }),
    staleTime: 5 * 60 * 1000,
    select: (page) => Object.fromEntries((page.content || []).map((e) => [e.id, e.nombreCompleto])),
  })
}

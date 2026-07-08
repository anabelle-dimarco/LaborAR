import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import {
  getTypes,
  getMyPermissions,
  requestPermission,
  getBalance,
  getInbox,
  approvePermission,
  rejectPermission,
} from './api'

// Estado del servidor + acciones de Permisos (React Query). Capa: feature/hooks.

export function useTypes() {
  return useQuery({ queryKey: ['permission-types'], queryFn: getTypes, staleTime: 10 * 60 * 1000 })
}

export function useMyPermissions(page = 0) {
  return useQuery({
    queryKey: ['my-permissions', page],
    queryFn: () => getMyPermissions(page),
    keepPreviousData: true,
  })
}

// El banco de días puede no existir (404 si RRHH no lo cargó) → no reintentar.
export function useLeaveBalance(employeeId, anio) {
  return useQuery({
    queryKey: ['leave-balance', employeeId, anio],
    queryFn: () => getBalance(employeeId, anio),
    enabled: !!employeeId,
    retry: false,
  })
}

export function useRequestPermission() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: requestPermission,
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['my-permissions'] })
      qc.invalidateQueries({ queryKey: ['leave-balance'] })
    },
  })
}

// --- Bandeja de aprobación ---

export function useInbox(filters) {
  return useQuery({
    queryKey: ['permission-inbox', filters],
    queryFn: () => getInbox(filters),
    keepPreviousData: true,
  })
}

export function useApprove() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: approvePermission,
    onSuccess: () => qc.invalidateQueries({ queryKey: ['permission-inbox'] }),
  })
}

export function useReject() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: ({ id, motivo }) => rejectPermission(id, motivo),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['permission-inbox'] }),
  })
}

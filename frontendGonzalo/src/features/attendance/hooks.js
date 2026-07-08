import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import {
  getToday,
  getHistory,
  checkIn,
  checkOut,
  breakStart,
  breakEnd,
  getTeam,
  getTeamSummary,
  getAlerts,
  reviewAlert,
  requestJustification,
} from './api'

// Estado del servidor + acciones de fichaje (React Query). Capa: feature/hooks.

export function useToday() {
  return useQuery({ queryKey: ['attendance-today'], queryFn: getToday })
}

export function useHistory(page = 0) {
  return useQuery({
    queryKey: ['attendance-history', page],
    queryFn: () => getHistory(page),
    keepPreviousData: true,
  })
}

// Tras cualquier marcación, refresca el estado de hoy y el historial.
function usePunch(fn) {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: fn,
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['attendance-today'] })
      qc.invalidateQueries({ queryKey: ['attendance-history'] })
    },
  })
}

export const useCheckIn = () => usePunch(checkIn)
export const useCheckOut = () => usePunch(checkOut)
export const useBreakStart = () => usePunch(breakStart)
export const useBreakEnd = () => usePunch(breakEnd)

// --- Equipo / alertas ---

export function useTeam(date, ids) {
  return useQuery({
    queryKey: ['team', date, ids],
    queryFn: () => getTeam(date, ids),
    enabled: ids.length > 0,
    keepPreviousData: true,
  })
}

export function useTeamSummary(date, ids) {
  return useQuery({
    queryKey: ['team-summary', date, ids],
    queryFn: () => getTeamSummary(date, ids),
    enabled: ids.length > 0,
    keepPreviousData: true,
  })
}

export function useAlerts(filters) {
  return useQuery({ queryKey: ['alerts', filters], queryFn: () => getAlerts(filters) })
}

function useAlertAction(fn) {
  const qc = useQueryClient()
  return useMutation({ mutationFn: fn, onSuccess: () => qc.invalidateQueries({ queryKey: ['alerts'] }) })
}

export const useReviewAlert = () => useAlertAction(reviewAlert)
export const useRequestJustification = () => useAlertAction(requestJustification)

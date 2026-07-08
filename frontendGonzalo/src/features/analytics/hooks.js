import { useQuery } from '@tanstack/react-query'
import { getDashboard, getHeadcount, getPunctuality, getPermissionsReport, getOkrsSummary } from './api'

// Estado del servidor de los reportes (React Query). Los reportes son de lectura. Capa: feature/hooks.

const opts = { staleTime: 60 * 1000 }

export const useDashboard = () => useQuery({ queryKey: ['an-dashboard'], queryFn: getDashboard, ...opts })
export const useHeadcount = () => useQuery({ queryKey: ['an-headcount'], queryFn: getHeadcount, ...opts })
export const usePunctuality = () => useQuery({ queryKey: ['an-punctuality'], queryFn: getPunctuality, ...opts })
export const usePermissionsReport = () =>
  useQuery({ queryKey: ['an-permissions'], queryFn: getPermissionsReport, ...opts })
export const useOkrsSummary = () => useQuery({ queryKey: ['an-okrs'], queryFn: getOkrsSummary, ...opts })

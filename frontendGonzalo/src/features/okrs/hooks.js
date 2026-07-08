import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { listObjectives, createCheckIn, listCheckIns, listTasks, updateTask, getTaskSummary } from './api'

// Estado del servidor + acciones de OKRs (React Query). Capa: feature/hooks.

export function useObjectives(page = 0) {
  return useQuery({ queryKey: ['objectives', page], queryFn: () => listObjectives(page), keepPreviousData: true })
}

export function useMyCheckIns(page = 0) {
  return useQuery({ queryKey: ['checkins', page], queryFn: () => listCheckIns(page), keepPreviousData: true })
}

export function useTasks(page = 0) {
  return useQuery({ queryKey: ['tasks', page], queryFn: () => listTasks(page), keepPreviousData: true })
}

export function useTaskSummary() {
  return useQuery({ queryKey: ['task-summary'], queryFn: getTaskSummary })
}

// Un check-in ENVIADO recalcula el progreso/salud de los objetivos → refrescar objetivos y check-ins.
export function useCreateCheckIn() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: createCheckIn,
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['objectives'] })
      qc.invalidateQueries({ queryKey: ['checkins'] })
    },
  })
}

export function useUpdateTask() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: ({ id, body }) => updateTask(id, body),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['tasks'] })
      qc.invalidateQueries({ queryKey: ['task-summary'] })
    },
  })
}

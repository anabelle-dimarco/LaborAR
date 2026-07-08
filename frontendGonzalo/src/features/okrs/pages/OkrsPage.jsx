import { useState } from 'react'
import { useObjectives, useTasks, useTaskSummary, useUpdateTask } from '../hooks'
import StatusBadge from '../../../components/ui/StatusBadge'
import CheckInModal from '../components/CheckInModal'

const ESTADOS_TAREA = ['NO_INICIADO', 'A_TIEMPO', 'EN_RIESGO', 'RETRASADO', 'BLOQUEADO', 'COMPLETADO']
const fmtDate = (d) => (d ? new Date(d + 'T00:00:00').toLocaleDateString('es-AR') : '—')

function ProgressBar({ value }) {
  return (
    <div className="h-2 w-full bg-surface-container-highest rounded-full overflow-hidden">
      <div
        className="h-full bg-primary rounded-full transition-all"
        style={{ width: `${Math.max(0, Math.min(100, value))}%` }}
      />
    </div>
  )
}

function Kpi({ label, value, accent }) {
  return (
    <div className="glass-card rounded-2xl p-5">
      <p className="font-body text-xs uppercase tracking-wide text-outline">{label}</p>
      <p className={`font-headline text-3xl mt-1 tabular-nums ${accent || 'text-on-surface'}`}>{value}</p>
    </div>
  )
}

export default function OkrsPage() {
  const { data: objData, isLoading: loadingObj } = useObjectives(0)
  const { data: taskData, isLoading: loadingTasks } = useTasks(0)
  const { data: summary } = useTaskSummary()
  const updateTask = useUpdateTask()
  const [checkInOpen, setCheckInOpen] = useState(false)

  const objectives = objData?.content ?? []
  const tasks = taskData?.content ?? []

  return (
    <div className="max-w-6xl">
      <div className="flex justify-between items-end mb-8">
        <div>
          <h2 className="font-headline text-3xl text-on-background mb-1">OKRs y Tareas</h2>
          <p className="font-body text-on-surface-variant">Tus objetivos, avances y tareas.</p>
        </div>
        <button
          onClick={() => setCheckInOpen(true)}
          disabled={objectives.length === 0}
          className="bg-primary text-on-primary px-6 py-3 rounded-xl font-body font-semibold flex items-center gap-2 hover:bg-primary-container transition-all active:scale-95 shadow-lg shadow-primary/20 disabled:opacity-50"
        >
          <span className="material-symbols-outlined">rate_review</span>
          Hacer check-in
        </button>
      </div>

      {/* Resumen de tareas */}
      <div className="grid grid-cols-2 md:grid-cols-4 gap-4 mb-10">
        <Kpi label="Tareas totales" value={summary?.total ?? '—'} />
        <Kpi label="Completadas" value={summary?.completadas ?? '—'} accent="text-primary" />
        <Kpi label="Próximas a vencer" value={summary?.proximasAVencer ?? '—'} accent="text-tertiary" />
        <Kpi label="Bloqueadas" value={summary?.bloqueadas ?? '—'} accent="text-error" />
      </div>

      {/* Objetivos */}
      <h3 className="font-headline text-xl mb-4">Mis objetivos</h3>
      {loadingObj ? (
        <p className="text-outline mb-10">Cargando objetivos…</p>
      ) : objectives.length === 0 ? (
        <div className="glass-card rounded-2xl p-12 text-center text-outline mb-10">
          <span className="material-symbols-outlined text-4xl">flag</span>
          <p className="mt-2">Todavía no tenés objetivos asignados.</p>
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4 mb-10">
          {objectives.map((o) => (
            <div key={o.id} className="glass-card rounded-2xl p-6">
              <div className="flex justify-between items-start gap-3 mb-3">
                <h4 className="font-headline text-lg text-on-surface">{o.titulo}</h4>
                <StatusBadge value={o.estadoSalud} />
              </div>
              {o.descripcion && <p className="text-sm text-on-surface-variant mb-4">{o.descripcion}</p>}
              <div className="flex items-center gap-3 mb-4">
                <ProgressBar value={o.progreso} />
                <span className="font-headline text-primary tabular-nums">{o.progreso}%</span>
              </div>
              {o.keyResults?.length > 0 && (
                <ul className="space-y-2 border-t border-outline-variant/50 pt-3">
                  {o.keyResults.map((kr) => (
                    <li key={kr.id} className="flex items-center gap-2 text-sm text-on-surface-variant">
                      <span className="material-symbols-outlined text-base text-primary">subdirectory_arrow_right</span>
                      {kr.titulo}
                      {kr.progreso != null && <span className="ml-auto tabular-nums text-outline">{kr.progreso}%</span>}
                    </li>
                  ))}
                </ul>
              )}
            </div>
          ))}
        </div>
      )}

      {/* Tareas */}
      <h3 className="font-headline text-xl mb-4">Mis tareas</h3>
      <div className="glass-card rounded-2xl overflow-hidden">
        <table className="w-full text-left">
          <thead className="bg-surface-container-low text-on-surface-variant">
            <tr>
              {['Tarea', 'Objetivo', 'Prioridad', 'Vence', 'Estado'].map((h) => (
                <th key={h} className="px-6 py-3 font-body text-xs uppercase tracking-wide">
                  {h}
                </th>
              ))}
            </tr>
          </thead>
          <tbody>
            {loadingTasks ? (
              <tr>
                <td colSpan={5} className="px-6 py-10 text-center text-outline">Cargando…</td>
              </tr>
            ) : tasks.length === 0 ? (
              <tr>
                <td colSpan={5} className="px-6 py-10 text-center text-outline">No tenés tareas asignadas.</td>
              </tr>
            ) : (
              tasks.map((t) => (
                <tr key={t.id} className="border-b border-outline-variant/50">
                  <td className="px-6 py-4 text-sm font-semibold text-on-surface">{t.titulo}</td>
                  <td className="px-6 py-4 text-sm text-on-surface-variant">{t.objectiveTitulo || '—'}</td>
                  <td className="px-6 py-4">
                    <StatusBadge value={t.prioridad} />
                  </td>
                  <td className="px-6 py-4 text-sm text-on-surface-variant">{fmtDate(t.fechaLimite)}</td>
                  <td className="px-6 py-4">
                    <select
                      value={t.estado}
                      disabled={updateTask.isPending}
                      onChange={(e) => updateTask.mutate({ id: t.id, body: { estado: e.target.value } })}
                      className="bg-surface-container-low border border-outline-variant rounded-lg px-3 py-1.5 text-xs focus:ring-2 focus:ring-primary outline-none"
                    >
                      {ESTADOS_TAREA.map((s) => (
                        <option key={s} value={s}>
                          {s.replace(/_/g, ' ')}
                        </option>
                      ))}
                    </select>
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>

      {checkInOpen && <CheckInModal objectives={objectives} onClose={() => setCheckInOpen(false)} />}
    </div>
  )
}

import { useState, useMemo } from 'react'
import { useTeam, useTeamSummary, useAlerts, useReviewAlert, useRequestJustification } from '../hooks'
import { useEmployeeMap } from '../../employees/hooks'
import StatusBadge from '../../../components/ui/StatusBadge'

const todayISO = () => new Date().toLocaleDateString('en-CA') // YYYY-MM-DD local
const fmtTime = (t) => (t ? t.slice(0, 5) : '—')
const fmtMin = (m) => (m == null ? '—' : `${Math.floor(m / 60)}h ${String(m % 60).padStart(2, '0')}m`)
const TIPO_LABEL = {
  ENTRADA_SIN_SALIDA: 'Entrada sin salida',
  AUSENCIA_SIN_PERMISO: 'Ausencia sin permiso',
  MARCACION_MANUAL_PENDIENTE: 'Marcación manual pendiente',
}

function Kpi({ label, value, accent }) {
  return (
    <div className="glass-card rounded-2xl p-5 text-center">
      <p className={`font-headline text-3xl tabular-nums ${accent || 'text-on-surface'}`}>{value}</p>
      <p className="font-body text-xs uppercase tracking-wide text-outline mt-1">{label}</p>
    </div>
  )
}

export default function EquipoAsistencia() {
  const [date, setDate] = useState(todayISO())
  const { data: nombres } = useEmployeeMap()
  const ids = useMemo(() => Object.keys(nombres || {}), [nombres])

  const { data: summary } = useTeamSummary(date, ids)
  const { data: team, isLoading } = useTeam(date, ids)
  const { data: alerts } = useAlerts({ estado: 'ACTIVA' })
  const review = useReviewAlert()
  const justify = useRequestJustification()

  return (
    <div className="max-w-6xl">
      <div className="flex justify-between items-end mb-8">
        <div>
          <h2 className="font-headline text-3xl text-on-background mb-1">Equipo</h2>
          <p className="font-body text-on-surface-variant">Asistencia del día y alertas de irregularidad.</p>
        </div>
        <input
          type="date"
          value={date}
          onChange={(e) => setDate(e.target.value)}
          className="bg-surface-container-low border border-outline-variant rounded-lg px-4 py-2.5 text-sm focus:ring-2 focus:ring-primary outline-none"
        />
      </div>

      {/* KPIs */}
      <div className="grid grid-cols-2 md:grid-cols-5 gap-4 mb-8">
        <Kpi label="Total" value={summary?.total ?? '—'} />
        <Kpi label="Presentes" value={summary?.presentes ?? '—'} accent="text-secondary" />
        <Kpi label="Ausentes" value={summary?.ausentes ?? '—'} accent="text-error" />
        <Kpi label="Con permiso" value={summary?.conPermiso ?? '—'} accent="text-primary" />
        <Kpi label="Sin marcar" value={summary?.sinMarcar ?? '—'} accent="text-tertiary" />
      </div>

      {/* Tabla del equipo */}
      <div className="glass-card rounded-2xl overflow-hidden mb-10">
        <table className="w-full text-left">
          <thead className="bg-surface-container-low text-on-surface-variant">
            <tr>
              {['Empleado', 'Estado', 'Entrada', 'Salida', 'Neto'].map((h) => (
                <th key={h} className="px-6 py-3 font-body text-xs uppercase tracking-wide">
                  {h}
                </th>
              ))}
            </tr>
          </thead>
          <tbody>
            {isLoading ? (
              <tr>
                <td colSpan={5} className="px-6 py-10 text-center text-outline">Cargando…</td>
              </tr>
            ) : (team || []).length === 0 ? (
              <tr>
                <td colSpan={5} className="px-6 py-10 text-center text-outline">Sin datos para esta fecha.</td>
              </tr>
            ) : (
              team.map((m) => (
                <tr key={m.employeeId} className="border-b border-outline-variant/50">
                  <td className="px-6 py-4 text-sm font-semibold text-on-surface">
                    {nombres?.[m.employeeId] || m.employeeId.slice(0, 8)}
                  </td>
                  <td className="px-6 py-4">
                    <StatusBadge value={m.estado} />
                  </td>
                  <td className="px-6 py-4 text-sm">{fmtTime(m.horaEntrada)}</td>
                  <td className="px-6 py-4 text-sm">{fmtTime(m.horaSalida)}</td>
                  <td className="px-6 py-4 text-sm font-semibold">{fmtMin(m.totalMinutos)}</td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>

      {/* Alertas activas */}
      <h3 className="font-headline text-xl mb-4">Alertas activas</h3>
      <div className="glass-card rounded-2xl overflow-hidden">
        <table className="w-full text-left">
          <thead className="bg-surface-container-low text-on-surface-variant">
            <tr>
              {['Tipo', 'Empleado', 'Fecha', 'Detalle', 'Acciones'].map((h) => (
                <th key={h} className="px-6 py-3 font-body text-xs uppercase tracking-wide">
                  {h}
                </th>
              ))}
            </tr>
          </thead>
          <tbody>
            {(alerts || []).length === 0 ? (
              <tr>
                <td colSpan={5} className="px-6 py-10 text-center text-outline">No hay alertas activas. 🎉</td>
              </tr>
            ) : (
              alerts.map((a) => (
                <tr key={a.id} className="border-b border-outline-variant/50">
                  <td className="px-6 py-4 text-sm font-semibold text-on-surface">{TIPO_LABEL[a.tipo] || a.tipo}</td>
                  <td className="px-6 py-4 text-sm">{nombres?.[a.employeeId] || a.employeeId.slice(0, 8)}</td>
                  <td className="px-6 py-4 text-sm text-on-surface-variant">{a.fecha}</td>
                  <td className="px-6 py-4 text-sm text-on-surface-variant">{a.detalle || '—'}</td>
                  <td className="px-6 py-4">
                    <div className="flex gap-2">
                      <button
                        onClick={() => review.mutate(a.id)}
                        disabled={review.isPending}
                        className="flex items-center gap-1 px-3 py-1.5 rounded-lg bg-secondary-container text-on-secondary-container text-xs font-semibold hover:opacity-90 disabled:opacity-50"
                      >
                        <span className="material-symbols-outlined text-base">visibility</span> Revisar
                      </button>
                      <button
                        onClick={() => justify.mutate(a.id)}
                        disabled={justify.isPending}
                        className="flex items-center gap-1 px-3 py-1.5 rounded-lg border border-outline-variant text-on-surface-variant text-xs font-semibold hover:bg-surface-container-high disabled:opacity-50"
                      >
                        <span className="material-symbols-outlined text-base">contact_mail</span> Pedir justificación
                      </button>
                    </div>
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>
    </div>
  )
}

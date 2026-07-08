import { useState } from 'react'
import { useInbox, useApprove, useReject } from '../hooks'
import { useEmployeeMap } from '../../employees/hooks'
import StatusBadge from '../../../components/ui/StatusBadge'
import { apiErrorMessage } from '../../../lib/api'

const FILTROS = [
  { value: 'PENDIENTE', label: 'Pendientes' },
  { value: 'APROBADO', label: 'Aprobados' },
  { value: 'RECHAZADO', label: 'Rechazados' },
  { value: '', label: 'Todos' },
]

const fmtFecha = (d) => (d ? new Date(d + 'T00:00:00').toLocaleDateString('es-AR') : '—')
function rango(p) {
  if (p.duracion === 'VARIOS_DIAS') return `${fmtFecha(p.fechaDesde)} → ${fmtFecha(p.fechaHasta)}`
  if (p.duracion === 'HORAS') return `${fmtFecha(p.fechaDesde)} · ${p.horasSolicitadas}h`
  return fmtFecha(p.fechaDesde)
}

export default function BandejaPermisos() {
  const [estado, setEstado] = useState('PENDIENTE')
  const { data, isLoading } = useInbox({ estado, page: 0 })
  const { data: nombres } = useEmployeeMap()
  const approve = useApprove()
  const reject = useReject()
  const [rejecting, setRejecting] = useState(null) // permiso a rechazar
  const [motivo, setMotivo] = useState('')
  const [error, setError] = useState(null)

  const items = data?.content ?? []

  const onApprove = (id) => {
    setError(null)
    approve.mutate(id, { onError: (e) => setError(apiErrorMessage(e, 'No se pudo aprobar')) })
  }
  const onReject = () => {
    setError(null)
    reject.mutate(
      { id: rejecting.id, motivo },
      {
        onSuccess: () => {
          setRejecting(null)
          setMotivo('')
        },
        onError: (e) => setError(apiErrorMessage(e, 'No se pudo rechazar')),
      },
    )
  }

  return (
    <div className="max-w-5xl">
      <h2 className="font-headline text-3xl text-on-background mb-1">Aprobación de permisos</h2>
      <p className="font-body text-on-surface-variant mb-6">Revisá y resolvé las solicitudes del equipo.</p>

      {error && (
        <div className="mb-4 flex items-center gap-2 bg-error-container text-on-error-container rounded-lg px-4 py-3 text-sm">
          <span className="material-symbols-outlined text-base">error</span>
          {error}
        </div>
      )}

      {/* Filtros */}
      <div className="flex gap-2 mb-6">
        {FILTROS.map((f) => (
          <button
            key={f.value}
            onClick={() => setEstado(f.value)}
            className={`px-4 py-2 rounded-full text-sm font-semibold transition-colors ${
              estado === f.value
                ? 'bg-primary text-on-primary'
                : 'bg-surface-container text-on-surface-variant hover:bg-surface-container-high'
            }`}
          >
            {f.label}
          </button>
        ))}
      </div>

      <div className="glass-card rounded-2xl overflow-hidden">
        <table className="w-full text-left">
          <thead className="bg-surface-container-low text-on-surface-variant">
            <tr>
              {['Empleado', 'Tipo', 'Cuándo', 'Estado', 'Acciones'].map((h) => (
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
            ) : items.length === 0 ? (
              <tr>
                <td colSpan={5} className="px-6 py-10 text-center text-outline">No hay solicitudes en este estado.</td>
              </tr>
            ) : (
              items.map((p) => (
                <tr key={p.id} className="border-b border-outline-variant/50">
                  <td className="px-6 py-4 text-sm font-semibold text-on-surface">
                    {nombres?.[p.employeeId] || p.employeeId.slice(0, 8)}
                  </td>
                  <td className="px-6 py-4 text-sm">{p.tipoNombre}</td>
                  <td className="px-6 py-4 text-sm text-on-surface-variant">{rango(p)}</td>
                  <td className="px-6 py-4">
                    <StatusBadge value={p.estado} />
                  </td>
                  <td className="px-6 py-4">
                    {p.estado === 'PENDIENTE' ? (
                      <div className="flex gap-2">
                        <button
                          onClick={() => onApprove(p.id)}
                          disabled={approve.isPending}
                          className="flex items-center gap-1 px-3 py-1.5 rounded-lg bg-secondary-container text-on-secondary-container text-xs font-semibold hover:opacity-90 disabled:opacity-50"
                        >
                          <span className="material-symbols-outlined text-base">check</span> Aprobar
                        </button>
                        <button
                          onClick={() => setRejecting(p)}
                          className="flex items-center gap-1 px-3 py-1.5 rounded-lg bg-error-container text-on-error-container text-xs font-semibold hover:opacity-90"
                        >
                          <span className="material-symbols-outlined text-base">close</span> Rechazar
                        </button>
                      </div>
                    ) : (
                      <span className="text-xs text-outline">—</span>
                    )}
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>

      {/* Modal de rechazo */}
      {rejecting && (
        <div className="fixed inset-0 z-[60] bg-black/40 flex items-center justify-center p-4" onClick={() => setRejecting(null)}>
          <div className="bg-surface rounded-2xl w-full max-w-md p-6 shadow-2xl" onClick={(e) => e.stopPropagation()}>
            <h3 className="font-headline text-lg mb-1">Rechazar solicitud</h3>
            <p className="text-sm text-on-surface-variant mb-4">
              {nombres?.[rejecting.employeeId] || 'Empleado'} · {rejecting.tipoNombre}
            </p>
            <textarea
              rows={3}
              autoFocus
              value={motivo}
              onChange={(e) => setMotivo(e.target.value)}
              placeholder="Motivo del rechazo (obligatorio)…"
              className="w-full bg-surface-container-low border border-outline-variant rounded-lg px-4 py-2.5 text-sm focus:ring-2 focus:ring-primary outline-none resize-none"
            />
            <div className="flex justify-end gap-3 mt-4">
              <button
                onClick={() => setRejecting(null)}
                className="px-4 py-2 rounded-xl border border-outline-variant text-sm hover:bg-surface-container-high"
              >
                Cancelar
              </button>
              <button
                onClick={onReject}
                disabled={!motivo.trim() || reject.isPending}
                className="px-4 py-2 rounded-xl bg-error text-on-error text-sm font-semibold hover:opacity-90 disabled:opacity-50"
              >
                Rechazar
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  )
}

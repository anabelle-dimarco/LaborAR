import { useState } from 'react'
import { useTypes, useMyPermissions, useLeaveBalance, useRequestPermission } from '../hooks'
import { useAuth } from '../../../context/AuthContext'
import StatusBadge from '../../../components/ui/StatusBadge'
import { apiErrorMessage } from '../../../lib/api'

const DURACIONES = [
  { value: 'DIA_COMPLETO', label: 'Día completo' },
  { value: 'HORAS', label: 'Por horas' },
  { value: 'VARIOS_DIAS', label: 'Varios días' },
]

const ANIO = new Date().getFullYear()
const fmtFecha = (d) => (d ? new Date(d + 'T00:00:00').toLocaleDateString('es-AR') : '—')

function rangoTexto(p) {
  if (p.duracion === 'VARIOS_DIAS') return `${fmtFecha(p.fechaDesde)} → ${fmtFecha(p.fechaHasta)}`
  if (p.duracion === 'HORAS') return `${fmtFecha(p.fechaDesde)} · ${p.horasSolicitadas}h`
  return fmtFecha(p.fechaDesde)
}

export default function MisPermisos() {
  const { user } = useAuth()
  const { data: types } = useTypes()
  const { data: mine, isLoading: loadingList } = useMyPermissions(0)
  const { data: balance, isError: sinBanco } = useLeaveBalance(user?.employeeId, ANIO)
  const solicitar = useRequestPermission()

  const [form, setForm] = useState({
    tipoId: '',
    duracion: 'DIA_COMPLETO',
    fechaDesde: '',
    fechaHasta: '',
    horasSolicitadas: '',
    detalles: '',
  })
  const [feedback, setFeedback] = useState(null)

  const set = (k) => (e) => setForm((f) => ({ ...f, [k]: e.target.value }))

  const onSubmit = (e) => {
    e.preventDefault()
    setFeedback(null)
    const body = {
      tipoId: form.tipoId,
      duracion: form.duracion,
      fechaDesde: form.fechaDesde,
      detalles: form.detalles || null,
      ...(form.duracion === 'VARIOS_DIAS' ? { fechaHasta: form.fechaHasta } : {}),
      ...(form.duracion === 'HORAS' ? { horasSolicitadas: Number(form.horasSolicitadas) } : {}),
    }
    solicitar.mutate(body, {
      onSuccess: (p) => {
        setFeedback({
          type: 'ok',
          text: `Solicitud enviada. Estado: ${p.estado}${
            p.estado === 'APROBADO' ? ' (auto-aprobada por anticipación 48h).' : '.'
          }`,
        })
        setForm({ tipoId: '', duracion: 'DIA_COMPLETO', fechaDesde: '', fechaHasta: '', horasSolicitadas: '', detalles: '' })
      },
      onError: (err) => setFeedback({ type: 'error', text: apiErrorMessage(err, 'No se pudo enviar la solicitud') }),
    })
  }

  return (
    <div className="max-w-6xl">
      <h2 className="font-headline text-3xl text-on-background mb-1">Permisos</h2>
      <p className="font-body text-on-surface-variant mb-8">Solicitá un permiso y seguí el estado de tus pedidos.</p>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6 mb-8">
        {/* Formulario */}
        <form onSubmit={onSubmit} className="glass-card rounded-2xl p-6 lg:col-span-2 space-y-5">
          <h3 className="font-headline text-lg">Nueva solicitud</h3>

          {feedback && (
            <div
              className={`flex items-center gap-2 rounded-lg px-4 py-3 text-sm ${
                feedback.type === 'ok'
                  ? 'bg-secondary-container text-on-secondary-container'
                  : 'bg-error-container text-on-error-container'
              }`}
            >
              <span className="material-symbols-outlined text-base">
                {feedback.type === 'ok' ? 'check_circle' : 'error'}
              </span>
              {feedback.text}
            </div>
          )}

          <Field label="Tipo de permiso">
            <select required value={form.tipoId} onChange={set('tipoId')} className={inputCls}>
              <option value="">Seleccioná un tipo…</option>
              {(types || []).map((t) => (
                <option key={t.id} value={t.id}>
                  {t.nombre}
                  {t.consumeDias ? ' (consume días)' : ''}
                </option>
              ))}
            </select>
          </Field>

          <Field label="Duración">
            <select value={form.duracion} onChange={set('duracion')} className={inputCls}>
              {DURACIONES.map((d) => (
                <option key={d.value} value={d.value}>
                  {d.label}
                </option>
              ))}
            </select>
          </Field>

          <div className="grid grid-cols-2 gap-4">
            <Field label={form.duracion === 'VARIOS_DIAS' ? 'Desde' : 'Fecha'}>
              <input type="date" required value={form.fechaDesde} onChange={set('fechaDesde')} className={inputCls} />
            </Field>
            {form.duracion === 'VARIOS_DIAS' && (
              <Field label="Hasta">
                <input type="date" required value={form.fechaHasta} onChange={set('fechaHasta')} className={inputCls} />
              </Field>
            )}
            {form.duracion === 'HORAS' && (
              <Field label="Cantidad de horas">
                <input
                  type="number"
                  min="1"
                  required
                  value={form.horasSolicitadas}
                  onChange={set('horasSolicitadas')}
                  placeholder="0"
                  className={inputCls}
                />
              </Field>
            )}
          </div>

          <Field label="Detalles (opcional)">
            <textarea
              rows={3}
              value={form.detalles}
              onChange={set('detalles')}
              placeholder="Breve explicación del motivo…"
              className={`${inputCls} resize-none`}
            />
          </Field>

          <button
            type="submit"
            disabled={solicitar.isPending}
            className="bg-primary text-on-primary px-6 py-3 rounded-xl font-body font-semibold flex items-center gap-2 hover:bg-primary-container transition-all active:scale-95 disabled:opacity-60"
          >
            <span className="material-symbols-outlined">
              {solicitar.isPending ? 'progress_activity' : 'send'}
            </span>
            Enviar solicitud
          </button>
        </form>

        {/* Saldo + info */}
        <div className="space-y-6">
          <div className="glass-card rounded-2xl p-6">
            <h3 className="font-body text-xs uppercase tracking-widest text-outline mb-4">Banco de días {ANIO}</h3>
            {sinBanco ? (
              <p className="text-sm text-on-surface-variant">RR.HH. todavía no cargó tu banco de días.</p>
            ) : !balance ? (
              <p className="text-sm text-outline">Cargando…</p>
            ) : (
              <div className="space-y-3">
                <Saldo label="Disponibles" value={balance.diasDisponibles} big />
                <Saldo label="Consumidos" value={balance.diasConsumidos} />
                <Saldo label="Total anual" value={balance.diasTotalAnual} />
              </div>
            )}
          </div>
          <div className="rounded-2xl p-6 bg-primary/5 border border-primary/20">
            <p className="text-sm text-on-surface-variant">
              <span className="font-semibold text-primary">Tip:</span> pedí con al menos{' '}
              <span className="font-semibold">48 horas</span> de anticipación para que se apruebe
              automáticamente.
            </p>
          </div>
        </div>
      </div>

      {/* Mis solicitudes */}
      <div className="glass-card rounded-2xl overflow-hidden">
        <div className="px-6 py-4 border-b border-outline-variant">
          <h3 className="font-headline text-lg">Mis solicitudes</h3>
        </div>
        <table className="w-full text-left">
          <thead className="bg-surface-container-low text-on-surface-variant">
            <tr>
              {['Tipo', 'Cuándo', 'Duración', 'Estado'].map((h) => (
                <th key={h} className="px-6 py-3 font-body text-xs uppercase tracking-wide">
                  {h}
                </th>
              ))}
            </tr>
          </thead>
          <tbody>
            {loadingList ? (
              <tr>
                <td colSpan={4} className="px-6 py-10 text-center text-outline">
                  Cargando…
                </td>
              </tr>
            ) : (mine?.content || []).length === 0 ? (
              <tr>
                <td colSpan={4} className="px-6 py-10 text-center text-outline">
                  Todavía no solicitaste ningún permiso.
                </td>
              </tr>
            ) : (
              mine.content.map((p) => (
                <tr key={p.id} className="border-b border-outline-variant/50">
                  <td className="px-6 py-4 text-sm font-semibold text-on-surface">{p.tipoNombre}</td>
                  <td className="px-6 py-4 text-sm">{rangoTexto(p)}</td>
                  <td className="px-6 py-4 text-sm text-on-surface-variant">{p.duracion}</td>
                  <td className="px-6 py-4">
                    <StatusBadge value={p.estado} />
                    {p.estado === 'RECHAZADO' && p.motivoRechazo && (
                      <p className="text-xs text-error mt-1">{p.motivoRechazo}</p>
                    )}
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

const inputCls =
  'w-full bg-surface-container-low border border-outline-variant rounded-lg px-4 py-2.5 text-sm focus:ring-2 focus:ring-primary outline-none'

function Field({ label, children }) {
  return (
    <label className="block">
      <span className="font-body text-xs uppercase tracking-wide text-outline">{label}</span>
      <div className="mt-1">{children}</div>
    </label>
  )
}

function Saldo({ label, value, big }) {
  return (
    <div className="flex items-center justify-between">
      <span className="text-sm text-on-surface-variant">{label}</span>
      <span className={`font-headline tabular-nums ${big ? 'text-2xl text-primary' : 'text-lg text-on-surface'}`}>
        {value}
      </span>
    </div>
  )
}

import { useEffect, useState } from 'react'
import { useToday, useHistory, useCheckIn, useCheckOut, useBreakStart, useBreakEnd } from '../hooks'
import { useAuth } from '../../../context/AuthContext'
import StatusBadge from '../../../components/ui/StatusBadge'
import { apiErrorMessage } from '../../../lib/api'

const fmtTime = (t) => (t ? t.slice(0, 5) : '—')
const fmtMin = (m) => (m == null ? '—' : `${Math.floor(m / 60)}h ${String(m % 60).padStart(2, '0')}m`)
const fmtDate = (d) =>
  d ? new Date(d + 'T00:00:00').toLocaleDateString('es-AR', { weekday: 'short', day: '2-digit', month: 'short' }) : ''

function LiveClock() {
  const [now, setNow] = useState(new Date())
  useEffect(() => {
    const id = setInterval(() => setNow(new Date()), 1000)
    return () => clearInterval(id)
  }, [])
  return (
    <div className="text-center">
      <div className="font-headline text-4xl text-on-surface tabular-nums">
        {now.toLocaleTimeString('es-AR', { hour12: false })}
      </div>
      <div className="font-body text-on-surface-variant capitalize">
        {now.toLocaleDateString('es-AR', { weekday: 'long', day: 'numeric', month: 'long', year: 'numeric' })}
      </div>
    </div>
  )
}

export default function MarcacionAsistencia() {
  const { user } = useAuth()
  const { data: today, isLoading } = useToday()
  const { data: history } = useHistory(0)
  const checkIn = useCheckIn()
  const checkOut = useCheckOut()
  const breakStart = useBreakStart()
  const breakEnd = useBreakEnd()
  const [msg, setMsg] = useState(null)

  const anyPending =
    checkIn.isPending || checkOut.isPending || breakStart.isPending || breakEnd.isPending

  const noFichado = !today?.horaEntrada
  const completo = Boolean(today?.horaSalida)
  const enTurno = today?.horaEntrada && !today?.horaSalida
  const openBreak = (today?.breaks || []).find((b) => !b.fin)

  const run = (mutation, arg) => {
    setMsg(null)
    mutation.mutate(arg, {
      onError: (e) => setMsg({ type: 'error', text: apiErrorMessage(e, 'No se pudo registrar la marca') }),
    })
  }

  // Config del botón central según el estado de la jornada.
  const punch = noFichado
    ? { label: 'Marcar Entrada', icon: 'login', action: () => run(checkIn), disabled: false }
    : completo
    ? { label: 'Jornada finalizada', icon: 'check_circle', action: null, disabled: true }
    : { label: 'Marcar Salida', icon: 'logout', action: () => run(checkOut), disabled: false }

  return (
    <div className="max-w-5xl">
      <h2 className="font-headline text-3xl text-on-background mb-1">Panel de Asistencia</h2>
      <p className="font-body text-on-surface-variant mb-8">
        Hola, <span className="font-semibold">{user?.email?.split('@')[0]}</span>. Registrá tu jornada.
      </p>

      {msg && (
        <div className="mb-6 flex items-center gap-2 bg-error-container text-on-error-container rounded-lg px-4 py-3 text-sm">
          <span className="material-symbols-outlined text-base">error</span>
          {msg.text}
        </div>
      )}

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 mb-8">
        {/* Fichaje */}
        <div className="glass-card rounded-2xl p-8 flex flex-col items-center justify-center gap-6">
          <LiveClock />
          <button
            onClick={punch.action || undefined}
            disabled={punch.disabled || anyPending || isLoading}
            className="w-44 h-44 rounded-full bg-primary text-on-primary flex flex-col items-center justify-center gap-2 shadow-xl shadow-primary/30 hover:scale-105 active:scale-95 transition-transform disabled:opacity-50 disabled:hover:scale-100"
          >
            <span className="material-symbols-outlined text-5xl" style={{ fontVariationSettings: "'FILL' 1" }}>
              {anyPending ? 'progress_activity' : punch.icon}
            </span>
            <span className="font-headline text-lg">{punch.label}</span>
          </button>

          {/* Controles de break (solo en turno) */}
          {enTurno &&
            (openBreak ? (
              <button
                onClick={() => run(breakEnd)}
                disabled={anyPending}
                className="flex items-center gap-2 px-5 py-2.5 rounded-xl bg-tertiary-fixed text-on-tertiary-fixed font-semibold hover:opacity-90 transition-opacity disabled:opacity-50"
              >
                <span className="material-symbols-outlined">restaurant</span> Terminar break
              </button>
            ) : (
              <button
                onClick={() => run(breakStart, 'ALMUERZO')}
                disabled={anyPending}
                className="flex items-center gap-2 px-5 py-2.5 rounded-xl border border-outline-variant text-on-surface-variant font-semibold hover:bg-surface-container-high transition-colors disabled:opacity-50"
              >
                <span className="material-symbols-outlined">coffee</span> Iniciar break
              </button>
            ))}
        </div>

        {/* Resumen de hoy */}
        <div className="glass-card rounded-2xl p-8">
          <div className="flex items-center justify-between mb-6">
            <h3 className="font-headline text-lg">Hoy</h3>
            {today?.estado && <StatusBadge value={today.estado} />}
          </div>
          <dl className="space-y-4">
            <Row label="Entrada" value={fmtTime(today?.horaEntrada)} icon="login" />
            <Row label="Salida" value={fmtTime(today?.horaSalida)} icon="logout" />
            <Row label="Tiempo neto" value={fmtMin(today?.totalMinutos)} icon="timer" />
            <Row
              label="Breaks"
              value={today?.breaks?.length ? `${today.breaks.length}` : '0'}
              icon="coffee"
            />
          </dl>
        </div>
      </div>

      {/* Historial */}
      <div className="glass-card rounded-2xl overflow-hidden">
        <div className="px-6 py-4 border-b border-outline-variant">
          <h3 className="font-headline text-lg">Últimas marcaciones</h3>
        </div>
        <table className="w-full text-left">
          <thead className="bg-surface-container-low text-on-surface-variant">
            <tr>
              {['Fecha', 'Entrada', 'Salida', 'Neto', 'Estado'].map((h) => (
                <th key={h} className="px-6 py-3 font-body text-xs uppercase tracking-wide">
                  {h}
                </th>
              ))}
            </tr>
          </thead>
          <tbody>
            {(history?.content || []).length === 0 ? (
              <tr>
                <td colSpan={5} className="px-6 py-10 text-center text-outline">
                  Todavía no hay marcaciones registradas.
                </td>
              </tr>
            ) : (
              history.content.map((r) => (
                <tr key={r.id || r.fecha} className="border-b border-outline-variant/50">
                  <td className="px-6 py-4 text-sm capitalize">{fmtDate(r.fecha)}</td>
                  <td className="px-6 py-4 text-sm">{fmtTime(r.horaEntrada)}</td>
                  <td className="px-6 py-4 text-sm">{fmtTime(r.horaSalida)}</td>
                  <td className="px-6 py-4 text-sm font-semibold">{fmtMin(r.totalMinutos)}</td>
                  <td className="px-6 py-4">
                    <StatusBadge value={r.estado} />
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

function Row({ label, value, icon }) {
  return (
    <div className="flex items-center justify-between">
      <dt className="flex items-center gap-2 text-on-surface-variant">
        <span className="material-symbols-outlined text-lg">{icon}</span>
        {label}
      </dt>
      <dd className="font-headline text-lg text-on-surface tabular-nums">{value}</dd>
    </div>
  )
}

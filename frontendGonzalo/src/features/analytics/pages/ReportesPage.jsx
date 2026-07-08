import { useDashboard, useHeadcount, usePunctuality, usePermissionsReport, useOkrsSummary } from '../hooks'

function KpiCard({ icon, label, value, sub, accent }) {
  return (
    <div className="glass-card rounded-2xl p-5">
      <div className="flex items-center gap-2 text-outline mb-2">
        <span className="material-symbols-outlined text-lg">{icon}</span>
        <span className="font-body text-xs uppercase tracking-wide">{label}</span>
      </div>
      <p className={`font-headline text-3xl tabular-nums ${accent || 'text-on-surface'}`}>{value}</p>
      {sub && <p className="text-xs text-outline mt-1">{sub}</p>}
    </div>
  )
}

function Section({ title, children }) {
  return (
    <div className="glass-card rounded-2xl p-6">
      <h3 className="font-headline text-lg mb-4">{title}</h3>
      {children}
    </div>
  )
}

// Lista de barras proporcionales (para distribuciones tipo Map<clave, número>).
function BarList({ data, suffix = '', pct = false }) {
  const entries = Object.entries(data || {})
  if (entries.length === 0) return <p className="text-sm text-outline">Sin datos.</p>
  const max = pct ? 100 : Math.max(1, ...entries.map(([, v]) => v))
  return (
    <div className="space-y-3">
      {entries.map(([k, v]) => (
        <div key={k}>
          <div className="flex justify-between text-sm mb-1">
            <span className="text-on-surface-variant">{k}</span>
            <span className="font-semibold tabular-nums">
              {pct ? v.toFixed(0) : v}
              {suffix}
            </span>
          </div>
          <div className="h-2 w-full bg-surface-container-highest rounded-full overflow-hidden">
            <div className="h-full bg-primary rounded-full" style={{ width: `${(v / max) * 100}%` }} />
          </div>
        </div>
      ))}
    </div>
  )
}

export default function ReportesPage() {
  const { data: dash, isLoading, isError } = useDashboard()
  const { data: hc } = useHeadcount()
  const { data: punt } = usePunctuality()
  const { data: perms } = usePermissionsReport()
  const { data: okrs } = useOkrsSummary()

  if (isError)
    return (
      <div className="text-error flex items-center gap-2">
        <span className="material-symbols-outlined">error</span>
        No se pudieron cargar los reportes.
      </div>
    )

  return (
    <div className="max-w-6xl">
      <h2 className="font-headline text-3xl text-on-background mb-1">Reportes</h2>
      <p className="font-body text-on-surface-variant mb-8">Visión consolidada de la organización.</p>

      {/* KPIs del dashboard */}
      <div className="grid grid-cols-2 md:grid-cols-5 gap-4 mb-8">
        <KpiCard
          icon="how_to_reg"
          label="Presentes hoy"
          value={isLoading ? '…' : `${dash.asistenciaHoyPresentes}/${dash.asistenciaHoyTotal}`}
          accent="text-secondary"
        />
        <KpiCard icon="pending_actions" label="Permisos pend." value={isLoading ? '…' : dash.permisosPendientes} accent="text-tertiary" />
        <KpiCard icon="warning" label="Alertas activas" value={isLoading ? '…' : dash.alertasActivas} accent="text-error" />
        <KpiCard
          icon="track_changes"
          label="OKR promedio"
          value={isLoading ? '…' : `${dash.okrsPromedioProgreso.toFixed(0)}%`}
          sub={isLoading ? '' : `${dash.okrsSaludables}/${dash.okrsTotal} saludables`}
          accent="text-primary"
        />
        <KpiCard icon="block" label="Tareas bloqueadas" value={isLoading ? '…' : dash.tareasBloqueadas} accent="text-error" />
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Headcount */}
        <Section title="Plantilla">
          {hc && (
            <>
              <div className="flex gap-6 mb-5">
                <div>
                  <p className="font-headline text-3xl text-on-surface tabular-nums">{hc.total}</p>
                  <p className="text-xs text-outline uppercase tracking-wide">Total</p>
                </div>
                <div>
                  <p className="font-headline text-3xl text-secondary tabular-nums">{hc.activos}</p>
                  <p className="text-xs text-outline uppercase tracking-wide">Activos</p>
                </div>
                <div>
                  <p className="font-headline text-3xl text-outline tabular-nums">{hc.inactivos}</p>
                  <p className="text-xs text-outline uppercase tracking-wide">Inactivos</p>
                </div>
              </div>
              <p className="font-body text-xs uppercase tracking-wide text-outline mb-2">Por área</p>
              <BarList data={hc.porArea} />
              <p className="font-body text-xs uppercase tracking-wide text-outline mt-5 mb-2">Por modalidad</p>
              <BarList data={hc.porModalidad} />
            </>
          )}
        </Section>

        {/* Puntualidad */}
        <Section title="Puntualidad (mes en curso)">
          {punt && (
            <>
              <div className="flex items-baseline gap-2 mb-5">
                <span className="font-headline text-4xl text-primary tabular-nums">{punt.general.toFixed(0)}%</span>
                <span className="text-sm text-outline">general</span>
              </div>
              <p className="font-body text-xs uppercase tracking-wide text-outline mb-2">Por área</p>
              <BarList data={punt.porArea} suffix="%" pct />
            </>
          )}
        </Section>

        {/* Permisos */}
        <Section title="Permisos">
          {perms && (
            <div className="grid grid-cols-2 gap-4">
              <Stat label="Total" value={perms.total} />
              <Stat label="Pendientes" value={perms.pendientes} accent="text-tertiary" />
              <Stat label="Aprobados" value={perms.aprobados} accent="text-secondary" />
              <Stat label="Rechazados" value={perms.rechazados} accent="text-error" />
              <Stat label="Horas a recuperar" value={perms.horasTotalesARecuperar} />
              <Stat label="Horas recuperadas" value={perms.horasTotalesRecuperadas} />
            </div>
          )}
        </Section>

        {/* OKRs */}
        <Section title="OKRs">
          {okrs && (
            <>
              <div className="flex items-baseline gap-2 mb-4">
                <span className="font-headline text-4xl text-primary tabular-nums">
                  {okrs.promedioProgreso.toFixed(0)}%
                </span>
                <span className="text-sm text-outline">progreso promedio</span>
              </div>
              <div className="grid grid-cols-3 gap-4 mb-4">
                <Stat label="Saludables" value={okrs.saludables} accent="text-secondary" />
                <Stat label="Precaución" value={okrs.precaucion} accent="text-tertiary" />
                <Stat label="En riesgo" value={okrs.enRiesgo} accent="text-error" />
              </div>
              <Stat label="Tasa de completitud" value={`${okrs.tasaCompletitud.toFixed(0)}%`} />
            </>
          )}
        </Section>
      </div>
    </div>
  )
}

function Stat({ label, value, accent }) {
  return (
    <div>
      <p className={`font-headline text-2xl tabular-nums ${accent || 'text-on-surface'}`}>{value}</p>
      <p className="text-xs text-outline uppercase tracking-wide">{label}</p>
    </div>
  )
}

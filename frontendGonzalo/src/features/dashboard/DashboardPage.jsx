import { Link } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'
import { ROLE_LABELS, ROLES } from '../../config'

// Home tras el login. Por ahora, bienvenida + accesos según rol.
const CARDS = [
  { to: '/empleados', icon: 'group', label: 'Empleados', roles: [ROLES.SUPERVISOR, ROLES.RRHH, ROLES.DIRECCION] },
  { to: '/asistencia', icon: 'calendar_today', label: 'Asistencia', roles: null },
  { to: '/permisos', icon: 'verified_user', label: 'Permisos', roles: null },
  { to: '/okrs', icon: 'track_changes', label: 'OKRs', roles: null },
  { to: '/reportes', icon: 'monitoring', label: 'Reportes', roles: [ROLES.RRHH, ROLES.DIRECCION] },
]

export default function DashboardPage() {
  const { user, hasRole } = useAuth()
  const cards = CARDS.filter((c) => !c.roles || hasRole(...c.roles))

  return (
    <div>
      <h2 className="font-headline text-3xl text-on-background mb-1">Bienvenido/a</h2>
      <p className="font-body text-on-surface-variant mb-10">
        Ingresaste como <span className="font-semibold text-on-surface">{ROLE_LABELS[user?.role]}</span>.
      </p>

      <div className="grid grid-cols-2 md:grid-cols-3 gap-4">
        {cards.map((c) => (
          <Link
            key={c.to}
            to={c.to}
            className="glass-card rounded-2xl p-6 flex items-center gap-4 hover:border-primary/50 transition-colors group"
          >
            <div className="w-12 h-12 rounded-xl bg-primary/10 text-primary flex items-center justify-center group-hover:bg-primary group-hover:text-on-primary transition-colors">
              <span className="material-symbols-outlined">{c.icon}</span>
            </div>
            <span className="font-body font-semibold text-on-surface">{c.label}</span>
          </Link>
        ))}
      </div>
    </div>
  )
}

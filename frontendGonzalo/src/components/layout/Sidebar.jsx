import { NavLink } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'
import { ROLES } from '../../config'

// Ítems de navegación con los roles que pueden verlos (espeja la matriz §1.3).
const NAV = [
  { to: '/', icon: 'dashboard', label: 'Dashboard', end: true, roles: null },
  {
    to: '/empleados',
    icon: 'group',
    label: 'Empleados',
    roles: [ROLES.SUPERVISOR, ROLES.RRHH, ROLES.DIRECCION],
  },
  {
    to: '/asistencia',
    icon: 'calendar_today',
    label: 'Asistencia',
    roles: [ROLES.ASESOR, ROLES.SUPERVISOR, ROLES.RRHH],
  },
  {
    to: '/equipo',
    icon: 'groups',
    label: 'Equipo',
    roles: [ROLES.SUPERVISOR, ROLES.RRHH, ROLES.DIRECCION],
  },
  {
    to: '/permisos',
    icon: 'verified_user',
    label: 'Permisos',
    roles: [ROLES.ASESOR, ROLES.SUPERVISOR, ROLES.RRHH],
  },
  {
    to: '/aprobaciones',
    icon: 'inbox',
    label: 'Aprobaciones',
    roles: [ROLES.SUPERVISOR, ROLES.RRHH],
  },
  { to: '/okrs', icon: 'track_changes', label: 'OKRs', roles: null },
  {
    to: '/reportes',
    icon: 'monitoring',
    label: 'Reportes',
    roles: [ROLES.RRHH, ROLES.DIRECCION],
  },
]

export default function Sidebar() {
  const { hasRole } = useAuth()
  const items = NAV.filter((i) => !i.roles || hasRole(...i.roles))

  return (
    <aside className="fixed left-0 top-0 h-screen w-sidebar-width bg-surface-container border-r border-outline-variant flex flex-col z-50">
      <div className="p-6 flex items-center gap-3">
        <div className="w-10 h-10 bg-primary flex items-center justify-center rounded-xl text-on-primary">
          <span className="material-symbols-outlined" style={{ fontVariationSettings: "'FILL' 1" }}>
            work
          </span>
        </div>
        <div>
          <h1 className="font-headline text-lg font-bold text-primary tracking-tight">LaborAR</h1>
          <p className="text-[10px] font-body uppercase tracking-widest text-outline">Enterprise HR</p>
        </div>
      </div>

      <nav className="mt-4 flex-1 flex flex-col">
        {items.map((item) => (
          <NavLink
            key={item.to}
            to={item.to}
            end={item.end}
            className={({ isActive }) =>
              `flex items-center gap-3 px-6 py-3 transition-colors ${
                isActive
                  ? 'text-primary bg-primary-container/10 border-l-4 border-primary font-semibold'
                  : 'text-on-surface-variant hover:bg-surface-container-high'
              }`
            }
          >
            <span className="material-symbols-outlined">{item.icon}</span>
            <span className="font-body text-sm">{item.label}</span>
          </NavLink>
        ))}
      </nav>
    </aside>
  )
}

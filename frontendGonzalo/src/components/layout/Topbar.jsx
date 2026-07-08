import { useNavigate } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'
import { ROLE_LABELS } from '../../config'

// Deriva un nombre legible a partir del email (mientras el usuario no traiga nombre propio).
function displayName(email) {
  if (!email) return 'Usuario'
  const base = email.split('@')[0].replace(/[._]/g, ' ')
  return base.replace(/\b\w/g, (c) => c.toUpperCase())
}

export default function Topbar() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()

  const onLogout = () => {
    logout()
    navigate('/login', { replace: true })
  }

  return (
    <header className="fixed top-0 right-0 left-sidebar-width h-16 bg-surface border-b border-outline-variant flex justify-end items-center px-8 z-40">
      <div className="flex items-center gap-6">
        <button className="relative text-on-surface-variant hover:text-primary transition-colors">
          <span className="material-symbols-outlined">notifications</span>
        </button>
        <div className="flex items-center gap-3 pl-4 border-l border-outline-variant">
          <div className="text-right">
            <p className="font-body text-sm font-semibold text-on-surface">{displayName(user?.email)}</p>
            <p className="text-[10px] font-body text-outline uppercase tracking-wide">
              {ROLE_LABELS[user?.role] || user?.role}
            </p>
          </div>
          <div className="w-10 h-10 rounded-full bg-primary/10 text-primary flex items-center justify-center font-headline font-bold ring-2 ring-primary/20">
            {displayName(user?.email).charAt(0)}
          </div>
          <button
            onClick={onLogout}
            title="Cerrar sesión"
            className="text-on-surface-variant hover:text-error transition-colors ml-2"
          >
            <span className="material-symbols-outlined">logout</span>
          </button>
        </div>
      </div>
    </header>
  )
}

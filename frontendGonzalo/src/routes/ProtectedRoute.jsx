import { Navigate, useLocation } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

// Guard de ruta que espeja el @PreAuthorize del backend (matriz §1.3):
// - sin sesión → login
// - con sesión pero sin el rol requerido → pantalla 403
// El backend SIEMPRE valida igual; esto es la capa de UX.
export default function ProtectedRoute({ roles, children }) {
  const { user, loading } = useAuth()
  const location = useLocation()

  if (loading) {
    return (
      <div className="min-h-screen flex items-center justify-center text-outline">
        <span className="material-symbols-outlined animate-spin">progress_activity</span>
      </div>
    )
  }

  if (!user) {
    return <Navigate to="/login" state={{ from: location }} replace />
  }

  if (roles && roles.length > 0 && !roles.includes(user.role)) {
    return (
      <div className="min-h-screen flex flex-col items-center justify-center gap-3 text-center px-6">
        <span className="material-symbols-outlined text-error text-5xl">block</span>
        <h1 className="font-headline text-2xl text-on-background">Acceso denegado</h1>
        <p className="text-on-surface-variant max-w-md">
          Tu rol no tiene permisos para ver esta sección.
        </p>
      </div>
    )
  }

  return children
}

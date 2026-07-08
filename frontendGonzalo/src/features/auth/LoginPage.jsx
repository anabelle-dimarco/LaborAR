import { useState } from 'react'
import { useNavigate, useLocation, Navigate } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'
import { apiErrorMessage } from '../../lib/api'

// Usuarios seed (dev) para agilizar las pruebas — se quitan en producción.
const SEED = [
  { email: 'ana.perez@laborar.com', label: 'Asesor' },
  { email: 'gonzalo.maurino@laborar.com', label: 'Supervisor' },
  { email: 'lucia.gomez@laborar.com', label: 'RR.HH.' },
  { email: 'direccion@laborar.com', label: 'Dirección' },
]

export default function LoginPage() {
  const { user, login } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('laborar123')
  const [error, setError] = useState(null)
  const [loading, setLoading] = useState(false)

  if (user) return <Navigate to="/" replace />

  const onSubmit = async (e) => {
    e.preventDefault()
    setError(null)
    setLoading(true)
    try {
      await login(email, password)
      const dest = location.state?.from?.pathname || '/'
      navigate(dest, { replace: true })
    } catch (err) {
      setError(apiErrorMessage(err, 'No se pudo iniciar sesión'))
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="min-h-screen flex items-center justify-center bg-background px-4">
      <div className="w-full max-w-md">
        <div className="flex flex-col items-center mb-8">
          <div className="w-14 h-14 bg-primary flex items-center justify-center rounded-2xl text-on-primary mb-4">
            <span className="material-symbols-outlined text-3xl" style={{ fontVariationSettings: "'FILL' 1" }}>
              work
            </span>
          </div>
          <h1 className="font-headline text-3xl font-bold text-primary tracking-tight">LaborAR</h1>
          <p className="text-xs font-body uppercase tracking-widest text-outline">Enterprise HR</p>
        </div>

        <form onSubmit={onSubmit} className="glass-card rounded-2xl p-8 shadow-lg shadow-primary/5">
          <h2 className="font-headline text-xl text-on-background mb-6">Iniciar sesión</h2>

          {error && (
            <div className="mb-4 flex items-center gap-2 bg-error-container text-on-error-container rounded-lg px-4 py-3 text-sm">
              <span className="material-symbols-outlined text-base">error</span>
              {error}
            </div>
          )}

          <label className="block mb-4">
            <span className="font-body text-xs uppercase tracking-wide text-outline">Email</span>
            <input
              type="email"
              required
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="tu@laborar.com"
              className="mt-1 w-full bg-surface-container-low border border-outline-variant rounded-lg px-4 py-3 font-body text-sm focus:ring-2 focus:ring-primary outline-none"
            />
          </label>

          <label className="block mb-6">
            <span className="font-body text-xs uppercase tracking-wide text-outline">Contraseña</span>
            <input
              type="password"
              required
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              className="mt-1 w-full bg-surface-container-low border border-outline-variant rounded-lg px-4 py-3 font-body text-sm focus:ring-2 focus:ring-primary outline-none"
            />
          </label>

          <button
            type="submit"
            disabled={loading}
            className="w-full bg-primary text-on-primary rounded-xl py-3 font-body font-semibold flex items-center justify-center gap-2 hover:bg-primary-container transition-all active:scale-[.99] disabled:opacity-60"
          >
            {loading ? (
              <span className="material-symbols-outlined animate-spin">progress_activity</span>
            ) : (
              <>
                <span className="material-symbols-outlined">login</span>
                Ingresar
              </>
            )}
          </button>
        </form>

        <div className="mt-6">
          <p className="text-center text-xs text-outline mb-2">Usuarios de prueba (contraseña: laborar123)</p>
          <div className="grid grid-cols-2 gap-2">
            {SEED.map((s) => (
              <button
                key={s.email}
                onClick={() => setEmail(s.email)}
                className="text-xs bg-surface-container hover:bg-surface-container-high rounded-lg px-3 py-2 text-on-surface-variant transition-colors"
              >
                {s.label}
              </button>
            ))}
          </div>
        </div>
      </div>
    </div>
  )
}

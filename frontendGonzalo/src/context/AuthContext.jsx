import { createContext, useContext, useEffect, useState, useCallback } from 'react'
import * as auth from '../lib/auth'

// Fuente única de verdad de la sesión: usuario actual (rol + employeeId).
// Toda la UI lee el rol de acá. Capa: context.
const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(true)

  // Al montar, si hay token guardado, resuelve el usuario con /auth/me.
  useEffect(() => {
    auth
      .fetchCurrentUser()
      .then(setUser)
      .catch(() => setUser(null))
      .finally(() => setLoading(false))
  }, [])

  const login = useCallback(async (email, password) => {
    const u = await auth.login(email, password)
    setUser(u)
    return u
  }, [])

  const logout = useCallback(() => {
    auth.logout()
    setUser(null)
  }, [])

  const hasRole = useCallback((...roles) => !!user && roles.includes(user.role), [user])

  return (
    <AuthContext.Provider value={{ user, loading, login, logout, hasRole }}>
      {children}
    </AuthContext.Provider>
  )
}

export function useAuth() {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth debe usarse dentro de <AuthProvider>')
  return ctx
}

import { api, tokenStore } from './api'

// Casos de uso de autenticación (contra el Identity service, vía gateway). Capa: lib.

export async function login(email, password) {
  const { data } = await api.post('/auth/login', { email, password })
  tokenStore.set(data.accessToken, data.refreshToken)
  return data.user // { id, email, role, employeeId, activo }
}

export function logout() {
  tokenStore.clear()
}

// Devuelve el usuario actual desde el token vigente (o null si no hay sesión válida).
export async function fetchCurrentUser() {
  if (!tokenStore.access()) return null
  const { data } = await api.get('/auth/me')
  return data
}

export function isAuthenticated() {
  return Boolean(tokenStore.access())
}

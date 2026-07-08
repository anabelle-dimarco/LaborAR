import axios from 'axios'
import { API_BASE, STORAGE } from '../config'

// Cliente HTTP único hacia el gateway. Capa: lib (infraestructura).
// Espeja el "token relay" del backend: acá el interceptor inyecta el JWT en cada request.
export const api = axios.create({ baseURL: API_BASE })

// ----- helpers de token (fuente única) -----
export const tokenStore = {
  access: () => localStorage.getItem(STORAGE.ACCESS),
  refresh: () => localStorage.getItem(STORAGE.REFRESH),
  set(access, refresh) {
    if (access) localStorage.setItem(STORAGE.ACCESS, access)
    if (refresh) localStorage.setItem(STORAGE.REFRESH, refresh)
  },
  clear() {
    localStorage.removeItem(STORAGE.ACCESS)
    localStorage.removeItem(STORAGE.REFRESH)
  },
}

// Request: agrega Authorization: Bearer <token> si hay sesión.
api.interceptors.request.use((config) => {
  const token = tokenStore.access()
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

// Response: ante un 401 intenta refrescar UNA vez; si no, cierra sesión.
let refreshing = null
api.interceptors.response.use(
  (res) => res,
  async (error) => {
    const original = error.config
    const status = error.response?.status
    const isAuthCall = original?.url?.includes('/auth/login') || original?.url?.includes('/auth/refresh')

    if (status === 401 && !original._retry && !isAuthCall && tokenStore.refresh()) {
      original._retry = true
      try {
        // Deduplica refrescos concurrentes.
        refreshing =
          refreshing ||
          api.post('/auth/refresh', { refreshToken: tokenStore.refresh() }).then((r) => {
            tokenStore.set(r.data.accessToken, r.data.refreshToken)
            return r.data.accessToken
          })
        const newToken = await refreshing
        refreshing = null
        original.headers.Authorization = `Bearer ${newToken}`
        return api(original)
      } catch (e) {
        refreshing = null
        tokenStore.clear()
        window.location.href = '/login'
        return Promise.reject(e)
      }
    }
    return Promise.reject(error)
  },
)

// Extrae un mensaje de error legible del envelope ApiError del backend.
export function apiErrorMessage(error, fallback = 'Ocurrió un error') {
  return error?.response?.data?.message || error?.message || fallback
}

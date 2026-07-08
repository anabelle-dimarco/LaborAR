// Configuración central del front.

// Base de la API: mismo origen (/api/v1) → Vite hace proxy al gateway (single-port).
export const API_BASE = '/api/v1'

// Roles del sistema (deben coincidir con el enum Role del backend / matriz §1.3).
export const ROLES = {
  ASESOR: 'ASESOR',
  SUPERVISOR: 'SUPERVISOR',
  RRHH: 'RRHH',
  DIRECCION: 'DIRECCION',
}

// Etiquetas legibles de cada rol para la UI.
export const ROLE_LABELS = {
  ASESOR: 'Asesor',
  SUPERVISOR: 'Supervisor',
  RRHH: 'RR.HH.',
  DIRECCION: 'Dirección',
}

// Claves de almacenamiento del token.
export const STORAGE = {
  ACCESS: 'laborar_access_token',
  REFRESH: 'laborar_refresh_token',
}

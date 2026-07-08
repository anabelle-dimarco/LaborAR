// Chip de estado reutilizable (ACTIVO / INACTIVO / etc.).
const STYLES = {
  // Empleados / permisos
  ACTIVO: 'bg-secondary-container text-on-secondary-container',
  INACTIVO: 'bg-surface-container-highest text-on-surface-variant',
  PENDIENTE: 'bg-tertiary-fixed text-on-tertiary-fixed',
  APROBADO: 'bg-secondary-container text-on-secondary-container',
  RECHAZADO: 'bg-error-container text-on-error-container',
  // Asistencia
  COMPLETO: 'bg-secondary-container text-on-secondary-container',
  PRESENTE: 'bg-secondary-container text-on-secondary-container',
  TARDE: 'bg-tertiary-fixed text-on-tertiary-fixed',
  SIN_SALIDA: 'bg-tertiary-fixed text-on-tertiary-fixed',
  AUSENTE: 'bg-error-container text-on-error-container',
  AUSENTE_JUST: 'bg-primary-fixed text-on-primary-fixed',
  SIN_MARCAR: 'bg-surface-container-highest text-on-surface-variant',
  // Salud de OKR
  SALUDABLE: 'bg-secondary-container text-on-secondary-container',
  PRECAUCION: 'bg-tertiary-fixed text-on-tertiary-fixed',
  EN_RIESGO: 'bg-error-container text-on-error-container',
  // Estado de tarea
  NO_INICIADO: 'bg-surface-container-highest text-on-surface-variant',
  A_TIEMPO: 'bg-secondary-container text-on-secondary-container',
  RETRASADO: 'bg-error-container text-on-error-container',
  COMPLETADO: 'bg-primary/15 text-primary',
  BLOQUEADO: 'bg-error-container text-on-error-container',
  // Prioridad
  ALTA: 'bg-error-container text-on-error-container',
  MEDIA: 'bg-tertiary-fixed text-on-tertiary-fixed',
  BAJA: 'bg-surface-container-highest text-on-surface-variant',
}

const LABELS = {
  SIN_SALIDA: 'SIN SALIDA',
  AUSENTE_JUST: 'JUSTIFICADO',
  SIN_MARCAR: 'SIN MARCAR',
  NO_INICIADO: 'NO INICIADO',
  A_TIEMPO: 'A TIEMPO',
  EN_RIESGO: 'EN RIESGO',
}

export default function StatusBadge({ value }) {
  if (!value) return null
  const cls = STYLES[value] || 'bg-surface-container-highest text-on-surface-variant'
  return (
    <span className={`inline-flex items-center px-3 py-1 rounded-full text-xs font-semibold ${cls}`}>
      {LABELS[value] || value}
    </span>
  )
}

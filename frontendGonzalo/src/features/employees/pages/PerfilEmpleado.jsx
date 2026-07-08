import { useState, useRef } from 'react'
import { useParams, Link } from 'react-router-dom'
import { useEmployee, useDocuments, useUploadDocument, useDeleteDocument } from '../hooks'
import { downloadDocument } from '../api'
import { useAuth } from '../../../context/AuthContext'
import { ROLES } from '../../../config'
import StatusBadge from '../../../components/ui/StatusBadge'
import { apiErrorMessage } from '../../../lib/api'

const TIPOS_DOC = ['CV', 'TITULO', 'RECIBO_SUELDO', 'OTRO']
const fmtFecha = (d) => (d ? new Date(d + 'T00:00:00').toLocaleDateString('es-AR') : '—')

function Dato({ label, value }) {
  return (
    <div>
      <p className="font-body text-xs uppercase tracking-wide text-outline">{label}</p>
      <p className="font-body text-on-surface mt-0.5">{value || '—'}</p>
    </div>
  )
}

export default function PerfilEmpleado() {
  const { id } = useParams()
  const { hasRole } = useAuth()
  const esRRHH = hasRole(ROLES.RRHH)
  const { data: emp, isLoading, isError, error } = useEmployee(id)

  if (isLoading) return <p className="text-outline">Cargando…</p>
  if (isError)
    return (
      <div className="text-error flex items-center gap-2">
        <span className="material-symbols-outlined">error</span>
        {apiErrorMessage(error, 'No se pudo cargar el empleado')}
      </div>
    )

  return (
    <div className="max-w-5xl">
      <Link to="/empleados" className="inline-flex items-center gap-1 text-sm text-primary hover:underline mb-4">
        <span className="material-symbols-outlined text-base">arrow_back</span> Volver al directorio
      </Link>

      {/* Cabecera */}
      <div className="glass-card rounded-2xl p-6 flex items-center gap-5 mb-6">
        <div className="w-16 h-16 rounded-full bg-primary/10 text-primary flex items-center justify-center font-headline text-2xl font-bold">
          {emp.nombreCompleto?.charAt(0)}
        </div>
        <div className="flex-1">
          <h2 className="font-headline text-2xl text-on-background">{emp.nombreCompleto}</h2>
          <p className="text-on-surface-variant">{emp.cargo || 'Sin cargo'} · {emp.areaNombre || 'Sin área'}</p>
        </div>
        <StatusBadge value={emp.estado} />
      </div>

      {/* Detalle */}
      <div className="glass-card rounded-2xl p-6 mb-6">
        <h3 className="font-headline text-lg mb-4">Datos</h3>
        <div className="grid grid-cols-2 md:grid-cols-3 gap-5">
          <Dato label="Legajo" value={emp.legajo} />
          <Dato label="DNI" value={emp.dni} />
          <Dato label="CUIL" value={emp.cuil} />
          <Dato label="Email" value={emp.email} />
          <Dato label="Teléfono" value={emp.telefono} />
          <Dato label="Supervisor" value={emp.supervisorNombre} />
          <Dato label="Modalidad" value={emp.modalidad} />
          <Dato label="Turno" value={emp.turno} />
          <Dato label="Horas semanales" value={emp.horasSemanales} />
          <Dato label="País" value={emp.pais} />
          <Dato label="Zona horaria" value={emp.zonaHoraria} />
          <Dato label="Ingreso" value={fmtFecha(emp.fechaIngreso)} />
        </div>
      </div>

      {/* Documentos (solo RRHH) */}
      {esRRHH ? (
        <Documentos employeeId={id} />
      ) : (
        <div className="glass-card rounded-2xl p-6 text-sm text-outline">
          Los documentos del legajo solo son visibles para RR.HH.
        </div>
      )}
    </div>
  )
}

function Documentos({ employeeId }) {
  const { data: docs, isLoading } = useDocuments(employeeId)
  const upload = useUploadDocument(employeeId)
  const del = useDeleteDocument(employeeId)
  const [tipo, setTipo] = useState('CV')
  const [error, setError] = useState(null)
  const fileRef = useRef(null)

  const onUpload = (e) => {
    const file = e.target.files?.[0]
    if (!file) return
    setError(null)
    upload.mutate(
      { tipo, file },
      {
        onError: (err) => setError(apiErrorMessage(err, 'No se pudo subir el documento')),
        onSettled: () => {
          if (fileRef.current) fileRef.current.value = ''
        },
      },
    )
  }

  return (
    <div className="glass-card rounded-2xl p-6">
      <div className="flex items-center justify-between mb-4">
        <h3 className="font-headline text-lg">Documentos</h3>
        <div className="flex items-center gap-2">
          <select
            value={tipo}
            onChange={(e) => setTipo(e.target.value)}
            className="bg-surface-container-low border border-outline-variant rounded-lg px-3 py-2 text-xs focus:ring-2 focus:ring-primary outline-none"
          >
            {TIPOS_DOC.map((t) => (
              <option key={t} value={t}>
                {t.replace('_', ' ')}
              </option>
            ))}
          </select>
          <button
            onClick={() => fileRef.current?.click()}
            disabled={upload.isPending}
            className="flex items-center gap-1 px-4 py-2 rounded-lg bg-primary text-on-primary text-xs font-semibold hover:bg-primary-container disabled:opacity-60"
          >
            <span className="material-symbols-outlined text-base">upload</span>
            {upload.isPending ? 'Subiendo…' : 'Subir'}
          </button>
          <input ref={fileRef} type="file" accept=".pdf,.jpg,.jpeg,.png" onChange={onUpload} className="hidden" />
        </div>
      </div>

      {error && <p className="text-sm text-error mb-3">{error}</p>}

      {isLoading ? (
        <p className="text-outline text-sm">Cargando documentos…</p>
      ) : (docs || []).length === 0 ? (
        <p className="text-outline text-sm py-6 text-center">Todavía no hay documentos cargados.</p>
      ) : (
        <ul className="divide-y divide-outline-variant/50">
          {docs.map((d) => (
            <li key={d.id} className="flex items-center gap-3 py-3">
              <span className="material-symbols-outlined text-primary">description</span>
              <div className="flex-1">
                <p className="font-body text-sm font-semibold text-on-surface">{d.nombreArchivo}</p>
                <p className="text-xs text-outline">
                  {d.tipo.replace('_', ' ')} · {d.formato} · {fmtFecha(d.fechaCarga?.slice(0, 10))}
                </p>
              </div>
              <button
                onClick={() => downloadDocument(employeeId, d.id, d.nombreArchivo)}
                title="Descargar"
                className="text-on-surface-variant hover:text-primary transition-colors"
              >
                <span className="material-symbols-outlined">download</span>
              </button>
              <button
                onClick={() => del.mutate(d.id)}
                title="Eliminar"
                className="text-on-surface-variant hover:text-error transition-colors"
              >
                <span className="material-symbols-outlined">delete</span>
              </button>
            </li>
          ))}
        </ul>
      )}
    </div>
  )
}

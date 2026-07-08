import { useState } from 'react'
import { useCreateEmployee, useAreas } from '../hooks'
import { apiErrorMessage } from '../../../lib/api'

const MODALIDADES = ['REMOTO', 'PRESENCIAL', 'HIBRIDO']
const TURNOS = ['MANANA', 'TARDE', 'COMPLETA']
const PAISES = ['AR', 'UY', 'CL', 'PY', 'BO', 'PE', 'CO', 'MX', 'BR']

const inputCls =
  'w-full bg-surface-container-low border border-outline-variant rounded-lg px-4 py-2.5 text-sm focus:ring-2 focus:ring-primary outline-none'

export default function NuevoEmpleadoModal({ onClose }) {
  const crear = useCreateEmployee()
  const { data: areas } = useAreas()
  const [error, setError] = useState(null)
  const [form, setForm] = useState({
    legajo: '',
    nombreCompleto: '',
    cargo: '',
    email: '',
    dni: '',
    areaId: '',
    modalidad: 'REMOTO',
    pais: 'AR',
    horasSemanales: '',
    turno: 'COMPLETA',
    fechaIngreso: '',
  })
  const set = (k) => (e) => setForm((f) => ({ ...f, [k]: e.target.value }))

  const onSubmit = (e) => {
    e.preventDefault()
    setError(null)
    const body = {
      legajo: form.legajo,
      nombreCompleto: form.nombreCompleto,
      cargo: form.cargo || null,
      email: form.email || null,
      dni: form.dni || null,
      areaId: form.areaId || null,
      modalidad: form.modalidad,
      pais: form.pais,
      turno: form.turno,
      horasSemanales: form.horasSemanales ? Number(form.horasSemanales) : null,
      fechaIngreso: form.fechaIngreso || null,
    }
    crear.mutate(body, {
      onSuccess: onClose,
      onError: (err) => setError(apiErrorMessage(err, 'No se pudo crear el empleado')),
    })
  }

  return (
    <div className="fixed inset-0 z-[60] bg-black/40 flex items-center justify-center p-4" onClick={onClose}>
      <form
        onSubmit={onSubmit}
        className="bg-surface rounded-2xl w-full max-w-2xl max-h-[90vh] overflow-y-auto shadow-2xl"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="flex items-center justify-between px-6 py-4 border-b border-outline-variant sticky top-0 bg-surface">
          <h3 className="font-headline text-xl">Nuevo empleado</h3>
          <button type="button" onClick={onClose} className="text-on-surface-variant hover:text-primary">
            <span className="material-symbols-outlined">close</span>
          </button>
        </div>

        <div className="p-6 space-y-4">
          {error && (
            <div className="flex items-center gap-2 bg-error-container text-on-error-container rounded-lg px-4 py-3 text-sm">
              <span className="material-symbols-outlined text-base">error</span>
              {error}
            </div>
          )}

          <div className="grid grid-cols-2 gap-4">
            <Field label="Legajo *">
              <input required value={form.legajo} onChange={set('legajo')} className={inputCls} />
            </Field>
            <Field label="Nombre completo *">
              <input required value={form.nombreCompleto} onChange={set('nombreCompleto')} className={inputCls} />
            </Field>
            <Field label="Cargo">
              <input value={form.cargo} onChange={set('cargo')} className={inputCls} />
            </Field>
            <Field label="Email">
              <input type="email" value={form.email} onChange={set('email')} className={inputCls} />
            </Field>
            <Field label="DNI">
              <input value={form.dni} onChange={set('dni')} placeholder="7 u 8 dígitos" className={inputCls} />
            </Field>
            <Field label="Área">
              <select value={form.areaId} onChange={set('areaId')} className={inputCls}>
                <option value="">Sin área</option>
                {(areas || []).map((a) => (
                  <option key={a.id} value={a.id}>
                    {a.nombre}
                  </option>
                ))}
              </select>
            </Field>
            <Field label="Modalidad">
              <select value={form.modalidad} onChange={set('modalidad')} className={inputCls}>
                {MODALIDADES.map((m) => (
                  <option key={m} value={m}>
                    {m}
                  </option>
                ))}
              </select>
            </Field>
            <Field label="País">
              <select value={form.pais} onChange={set('pais')} className={inputCls}>
                {PAISES.map((p) => (
                  <option key={p} value={p}>
                    {p}
                  </option>
                ))}
              </select>
            </Field>
            <Field label="Turno">
              <select value={form.turno} onChange={set('turno')} className={inputCls}>
                {TURNOS.map((t) => (
                  <option key={t} value={t}>
                    {t}
                  </option>
                ))}
              </select>
            </Field>
            <Field label="Horas semanales">
              <input type="number" min="1" value={form.horasSemanales} onChange={set('horasSemanales')} className={inputCls} />
            </Field>
            <Field label="Fecha de ingreso">
              <input type="date" value={form.fechaIngreso} onChange={set('fechaIngreso')} className={inputCls} />
            </Field>
          </div>
        </div>

        <div className="flex justify-end gap-3 px-6 py-4 border-t border-outline-variant sticky bottom-0 bg-surface">
          <button type="button" onClick={onClose} className="px-5 py-2.5 rounded-xl border border-outline-variant text-sm hover:bg-surface-container-high">
            Cancelar
          </button>
          <button
            type="submit"
            disabled={crear.isPending}
            className="px-5 py-2.5 rounded-xl bg-primary text-on-primary text-sm font-semibold flex items-center gap-2 hover:bg-primary-container transition-all disabled:opacity-60"
          >
            <span className="material-symbols-outlined text-base">person_add</span>
            Crear empleado
          </button>
        </div>
      </form>
    </div>
  )
}

function Field({ label, children }) {
  return (
    <label className="block">
      <span className="font-body text-xs uppercase tracking-wide text-outline">{label}</span>
      <div className="mt-1">{children}</div>
    </label>
  )
}

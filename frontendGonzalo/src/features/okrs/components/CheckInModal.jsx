import { useState } from 'react'
import { useCreateCheckIn } from '../hooks'
import { apiErrorMessage } from '../../../lib/api'

// Modal del check-in semanal: reportar el nuevo progreso de cada objetivo + narrativa.
// Enviar (ENVIADO) aplica el progreso a los objetivos; Guardar borrador solo guarda.
export default function CheckInModal({ objectives, onClose }) {
  const createCheckIn = useCreateCheckIn()
  const [progresos, setProgresos] = useState(() =>
    Object.fromEntries(objectives.map((o) => [o.id, o.progreso])),
  )
  const [victorias, setVictorias] = useState('')
  const [impedimentos, setImpedimentos] = useState('')
  const [error, setError] = useState(null)

  const submit = (estado) => {
    setError(null)
    const body = {
      victorias: victorias || null,
      impedimentos: impedimentos || null,
      solicitaApoyo: false,
      estado,
      items: objectives.map((o) => ({ objectiveId: o.id, progreso: Number(progresos[o.id]) })),
    }
    createCheckIn.mutate(body, {
      onSuccess: onClose,
      onError: (e) => setError(apiErrorMessage(e, 'No se pudo guardar el check-in')),
    })
  }

  return (
    <div className="fixed inset-0 z-[60] bg-black/40 flex items-center justify-center p-4" onClick={onClose}>
      <div
        className="bg-surface rounded-2xl w-full max-w-2xl max-h-[90vh] overflow-y-auto shadow-2xl"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="flex items-center justify-between px-6 py-4 border-b border-outline-variant sticky top-0 bg-surface">
          <h3 className="font-headline text-xl">Check-in semanal</h3>
          <button onClick={onClose} className="text-on-surface-variant hover:text-primary">
            <span className="material-symbols-outlined">close</span>
          </button>
        </div>

        <div className="p-6 space-y-6">
          {error && (
            <div className="flex items-center gap-2 bg-error-container text-on-error-container rounded-lg px-4 py-3 text-sm">
              <span className="material-symbols-outlined text-base">error</span>
              {error}
            </div>
          )}

          <div className="space-y-5">
            {objectives.map((o) => (
              <div key={o.id}>
                <div className="flex justify-between items-center mb-1">
                  <span className="font-body font-semibold text-on-surface">{o.titulo}</span>
                  <span className="font-headline text-primary tabular-nums">{progresos[o.id]}%</span>
                </div>
                <input
                  type="range"
                  min="0"
                  max="100"
                  value={progresos[o.id]}
                  onChange={(e) => setProgresos((p) => ({ ...p, [o.id]: e.target.value }))}
                  className="w-full accent-primary"
                />
              </div>
            ))}
          </div>

          <label className="block">
            <span className="font-body text-xs uppercase tracking-wide text-outline">Victorias de la semana</span>
            <textarea
              rows={2}
              value={victorias}
              onChange={(e) => setVictorias(e.target.value)}
              className="mt-1 w-full bg-surface-container-low border border-outline-variant rounded-lg px-4 py-2.5 text-sm focus:ring-2 focus:ring-primary outline-none resize-none"
            />
          </label>
          <label className="block">
            <span className="font-body text-xs uppercase tracking-wide text-outline">Impedimentos</span>
            <textarea
              rows={2}
              value={impedimentos}
              onChange={(e) => setImpedimentos(e.target.value)}
              className="mt-1 w-full bg-surface-container-low border border-outline-variant rounded-lg px-4 py-2.5 text-sm focus:ring-2 focus:ring-primary outline-none resize-none"
            />
          </label>
        </div>

        <div className="flex justify-end gap-3 px-6 py-4 border-t border-outline-variant sticky bottom-0 bg-surface">
          <button
            onClick={() => submit('BORRADOR')}
            disabled={createCheckIn.isPending}
            className="px-5 py-2.5 rounded-xl border border-outline-variant text-on-surface font-semibold hover:bg-surface-container-high transition-colors disabled:opacity-60"
          >
            Guardar borrador
          </button>
          <button
            onClick={() => submit('ENVIADO')}
            disabled={createCheckIn.isPending}
            className="px-5 py-2.5 rounded-xl bg-primary text-on-primary font-semibold flex items-center gap-2 hover:bg-primary-container transition-all disabled:opacity-60"
          >
            <span className="material-symbols-outlined">send</span>
            Enviar
          </button>
        </div>
      </div>
    </div>
  )
}

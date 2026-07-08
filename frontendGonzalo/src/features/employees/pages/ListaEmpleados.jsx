import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useEmployees, useAreas } from '../hooks'
import { useAuth } from '../../../context/AuthContext'
import { ROLES } from '../../../config'
import StatusBadge from '../../../components/ui/StatusBadge'
import { apiErrorMessage } from '../../../lib/api'
import NuevoEmpleadoModal from '../components/NuevoEmpleadoModal'

function Avatar({ nombre, fotoUrl }) {
  if (fotoUrl) {
    return <img src={fotoUrl} alt={nombre} className="w-9 h-9 rounded-full object-cover" />
  }
  const initial = (nombre || '?').charAt(0).toUpperCase()
  return (
    <div className="w-9 h-9 rounded-full bg-primary/10 text-primary flex items-center justify-center font-headline font-bold text-sm">
      {initial}
    </div>
  )
}

export default function ListaEmpleados() {
  const { hasRole } = useAuth()
  const navigate = useNavigate()
  const [search, setSearch] = useState('')
  const [areaId, setAreaId] = useState('')
  const [estado, setEstado] = useState('')
  const [page, setPage] = useState(0)
  const [modalOpen, setModalOpen] = useState(false)

  const params = {
    page,
    size: 10,
    ...(search ? { search } : {}),
    ...(areaId ? { area: areaId } : {}),
    ...(estado ? { estado } : {}),
  }

  const { data, isLoading, isError, error, isFetching } = useEmployees(params)
  const { data: areas } = useAreas()

  const employees = data?.content ?? []
  const totalPages = data?.totalPages ?? 0
  const total = data?.totalElements ?? 0

  const resetTo = (setter) => (e) => {
    setter(e.target.value)
    setPage(0)
  }

  return (
    <div>
      {/* Header */}
      <div className="flex justify-between items-end mb-8">
        <div>
          <h2 className="font-headline text-3xl text-on-background mb-1">Directorio de Empleados</h2>
          <p className="font-body text-on-surface-variant">
            Gestiona y visualiza el equipo de LaborAR{total ? ` · ${total} empleados` : ''}
          </p>
        </div>
        {hasRole(ROLES.RRHH) && (
          <button
            onClick={() => setModalOpen(true)}
            className="bg-primary text-on-primary px-6 py-3 rounded-xl font-body font-semibold flex items-center gap-2 hover:bg-primary-container transition-all active:scale-95 shadow-lg shadow-primary/20"
          >
            <span className="material-symbols-outlined">person_add</span>
            Añadir Empleado
          </button>
        )}
      </div>

      {/* Filtros */}
      <div className="glass-card rounded-2xl p-6 flex flex-wrap items-center gap-6 mb-6">
        <div className="flex flex-col gap-2 flex-1 min-w-[220px]">
          <label className="font-body text-xs uppercase tracking-wide text-outline">Buscar</label>
          <div className="flex items-center gap-2 bg-surface-container-low border border-outline-variant rounded-lg px-3 py-2">
            <span className="material-symbols-outlined text-outline text-lg">search</span>
            <input
              value={search}
              onChange={resetTo(setSearch)}
              placeholder="Nombre, DNI o email…"
              className="bg-transparent text-sm w-full outline-none"
            />
          </div>
        </div>
        <div className="flex flex-col gap-2">
          <label className="font-body text-xs uppercase tracking-wide text-outline">Área</label>
          <select
            value={areaId}
            onChange={resetTo(setAreaId)}
            className="bg-surface-container-low border border-outline-variant rounded-lg px-4 py-2 text-sm focus:ring-2 focus:ring-primary outline-none min-w-[180px]"
          >
            <option value="">Todas las áreas</option>
            {(areas ?? []).map((a) => (
              <option key={a.id} value={a.id}>
                {a.nombre}
              </option>
            ))}
          </select>
        </div>
        <div className="flex flex-col gap-2">
          <label className="font-body text-xs uppercase tracking-wide text-outline">Estado</label>
          <select
            value={estado}
            onChange={resetTo(setEstado)}
            className="bg-surface-container-low border border-outline-variant rounded-lg px-4 py-2 text-sm focus:ring-2 focus:ring-primary outline-none min-w-[150px]"
          >
            <option value="">Todos</option>
            <option value="ACTIVO">Activo</option>
            <option value="INACTIVO">Inactivo</option>
          </select>
        </div>
      </div>

      {/* Tabla */}
      <div className="glass-card rounded-2xl overflow-hidden">
        {isError ? (
          <div className="p-10 text-center text-error flex flex-col items-center gap-2">
            <span className="material-symbols-outlined text-3xl">error</span>
            {apiErrorMessage(error, 'No se pudieron cargar los empleados')}
          </div>
        ) : isLoading ? (
          <div className="p-16 text-center text-outline flex flex-col items-center gap-2">
            <span className="material-symbols-outlined animate-spin text-3xl">progress_activity</span>
            Cargando…
          </div>
        ) : employees.length === 0 ? (
          <div className="p-16 text-center text-outline flex flex-col items-center gap-2">
            <span className="material-symbols-outlined text-3xl">search_off</span>
            No hay empleados que coincidan con el filtro.
          </div>
        ) : (
          <table className="w-full">
            <thead>
              <tr className="border-b border-outline-variant text-left">
                {['Empleado', 'Cargo', 'Área', 'Supervisor', 'Modalidad', 'Estado'].map((h) => (
                  <th key={h} className="px-6 py-4 font-body text-xs uppercase tracking-wide text-outline">
                    {h}
                  </th>
                ))}
              </tr>
            </thead>
            <tbody>
              {employees.map((e) => (
                <tr
                  key={e.id}
                  onClick={() => navigate(`/empleados/${e.id}`)}
                  className="border-b border-outline-variant/50 hover:bg-surface-container-high/40 transition-colors cursor-pointer"
                >
                  <td className="px-6 py-4">
                    <div className="flex items-center gap-3">
                      <Avatar nombre={e.nombreCompleto} fotoUrl={e.fotoUrl} />
                      <span className="font-body font-semibold text-on-surface">{e.nombreCompleto}</span>
                    </div>
                  </td>
                  <td className="px-6 py-4 text-sm text-on-surface-variant">{e.cargo || '—'}</td>
                  <td className="px-6 py-4 text-sm text-on-surface-variant">{e.areaNombre || 'Sin área'}</td>
                  <td className="px-6 py-4 text-sm text-on-surface-variant">{e.supervisorNombre || '—'}</td>
                  <td className="px-6 py-4 text-sm text-on-surface-variant">{e.modalidad || '—'}</td>
                  <td className="px-6 py-4">
                    <StatusBadge value={e.estado} />
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}

        {/* Paginación */}
        {totalPages > 1 && (
          <div className="flex items-center justify-between px-6 py-4 border-t border-outline-variant">
            <span className="text-xs text-outline">
              Página {page + 1} de {totalPages} {isFetching && '· actualizando…'}
            </span>
            <div className="flex gap-2">
              <button
                disabled={page === 0}
                onClick={() => setPage((p) => Math.max(0, p - 1))}
                className="px-3 py-1.5 rounded-lg border border-outline-variant text-sm disabled:opacity-40 hover:bg-surface-container-high transition-colors"
              >
                Anterior
              </button>
              <button
                disabled={page + 1 >= totalPages}
                onClick={() => setPage((p) => p + 1)}
                className="px-3 py-1.5 rounded-lg border border-outline-variant text-sm disabled:opacity-40 hover:bg-surface-container-high transition-colors"
              >
                Siguiente
              </button>
            </div>
          </div>
        )}
      </div>

      {modalOpen && <NuevoEmpleadoModal onClose={() => setModalOpen(false)} />}
    </div>
  )
}

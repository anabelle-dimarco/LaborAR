import { Routes, Route, Navigate } from 'react-router-dom'
import ProtectedRoute from './routes/ProtectedRoute'
import Shell from './components/layout/Shell'
import Placeholder from './components/ui/Placeholder'
import { ROLES } from './config'

import LoginPage from './features/auth/LoginPage'
import DashboardPage from './features/dashboard/DashboardPage'
import ListaEmpleados from './features/employees/pages/ListaEmpleados'
import PerfilEmpleado from './features/employees/pages/PerfilEmpleado'
import MarcacionAsistencia from './features/attendance/pages/MarcacionAsistencia'
import EquipoAsistencia from './features/attendance/pages/EquipoAsistencia'
import MisPermisos from './features/permissions/pages/MisPermisos'
import BandejaPermisos from './features/permissions/pages/BandejaPermisos'
import OkrsPage from './features/okrs/pages/OkrsPage'
import ReportesPage from './features/analytics/pages/ReportesPage'

// Mapa de rutas. Cada rama protegida declara los roles que la pueden ver (matriz §1.3).
export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />

      <Route
        element={
          <ProtectedRoute>
            <Shell />
          </ProtectedRoute>
        }
      >
        <Route index element={<DashboardPage />} />

        <Route
          path="empleados"
          element={
            <ProtectedRoute roles={[ROLES.SUPERVISOR, ROLES.RRHH, ROLES.DIRECCION]}>
              <ListaEmpleados />
            </ProtectedRoute>
          }
        />
        <Route
          path="empleados/:id"
          element={
            <ProtectedRoute roles={[ROLES.SUPERVISOR, ROLES.RRHH, ROLES.DIRECCION]}>
              <PerfilEmpleado />
            </ProtectedRoute>
          }
        />

        <Route
          path="asistencia"
          element={
            <ProtectedRoute roles={[ROLES.ASESOR, ROLES.SUPERVISOR, ROLES.RRHH]}>
              <MarcacionAsistencia />
            </ProtectedRoute>
          }
        />
        <Route
          path="equipo"
          element={
            <ProtectedRoute roles={[ROLES.SUPERVISOR, ROLES.RRHH, ROLES.DIRECCION]}>
              <EquipoAsistencia />
            </ProtectedRoute>
          }
        />
        <Route
          path="permisos"
          element={
            <ProtectedRoute roles={[ROLES.ASESOR, ROLES.SUPERVISOR, ROLES.RRHH]}>
              <MisPermisos />
            </ProtectedRoute>
          }
        />
        <Route
          path="aprobaciones"
          element={
            <ProtectedRoute roles={[ROLES.SUPERVISOR, ROLES.RRHH]}>
              <BandejaPermisos />
            </ProtectedRoute>
          }
        />
        <Route path="okrs" element={<OkrsPage />} />
        <Route
          path="reportes"
          element={
            <ProtectedRoute roles={[ROLES.RRHH, ROLES.DIRECCION]}>
              <ReportesPage />
            </ProtectedRoute>
          }
        />
      </Route>

      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}

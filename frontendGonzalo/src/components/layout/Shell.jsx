import { Outlet } from 'react-router-dom'
import Sidebar from './Sidebar'
import Topbar from './Topbar'

// Layout de las rutas autenticadas: sidebar fija + topbar + contenido.
export default function Shell() {
  return (
    <div className="min-h-screen bg-background text-on-background">
      <Sidebar />
      <Topbar />
      <main className="ml-sidebar-width pt-24 px-8 pb-12">
        <Outlet />
      </main>
    </div>
  )
}

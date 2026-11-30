
import { Outlet } from 'react-router-dom'
import { Bell, UserRound, LogOut } from 'lucide-react'
import Sidebar from '../components/Sidebar'

export default function MainLayout({ user, onLogout }) {
  return (
    <div className="app-layout">

      <Sidebar />

      <div className="main-container">

        <header className="topbar">

          <div className="topbar-title">
            <h2>Little Summit Studio</h2>
            <p>Gestão de estoque e produção</p>
          </div>

          <div className="topbar-actions">

            <button
              className="notification-button"
              aria-label="Notificações"
            >
              <Bell size={22} />
            </button>

            <div className="user-profile">

              <div className="user-avatar">
                <UserRound size={22} />
              </div>

              <div className="user-info">
                <strong>{user}</strong>
                <small>Usuário autenticado</small>
              </div>

            </div>

            <button
              className="logout-button"
              onClick={onLogout}
              title="Sair da conta"
              aria-label="Sair da conta"
            >
              <LogOut size={20} />
              <span>Sair</span>
            </button>

          </div>

        </header>

        <main className="page-content">
          <Outlet />
        </main>

      </div>

    </div>
  )
}

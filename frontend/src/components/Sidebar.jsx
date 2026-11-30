
import {
  LayoutDashboard,
  Package,
  Boxes,
  Warehouse,
  Factory,
  History,
  Sparkles
} from 'lucide-react'

import { NavLink } from 'react-router-dom'

const menu = [
  { name: 'Visão geral', path: '/', icon: LayoutDashboard },
  { name: 'Produtos', path: '/produtos', icon: Package },
  { name: 'Materiais', path: '/materiais', icon: Boxes },
  { name: 'Estoque', path: '/estoque', icon: Warehouse },
  { name: 'Produção', path: '/producao', icon: Factory },
  { name: 'Histórico', path: '/historico', icon: History },
  { name: 'Summit AI', path: '/summit-ai', icon: Sparkles }
]

export default function Sidebar() {
  return (
    <aside className="sidebar">

      <div className="sidebar-brand">
        <img
          src="/icon-512.png"
          alt="Little Summit Studio"
        />
        <span>GESTÃO INTELIGENTE</span>
      </div>

      <div className="menu-label">MENU PRINCIPAL</div>

      <nav className="sidebar-menu">
        {menu.map(({ name, path, icon: Icon }) => (
          <NavLink
            key={path}
            to={path}
            end={path === '/'}
            className={({ isActive }) =>
              `menu-item ${isActive ? 'active' : ''}`
            }
          >
            <Icon size={20} />
            <span>{name}</span>
          </NavLink>
        ))}
      </nav>

      <div className="sidebar-footer">
        <span>Little Summit Studio</span>
        <small>Sistema de Gestão • v1.0</small>
      </div>

    </aside>
  )
}

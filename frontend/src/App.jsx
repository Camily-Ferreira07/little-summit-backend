
import { useState } from 'react'
import {
  BrowserRouter,
  Routes,
  Route,
  Navigate
} from 'react-router-dom'

import Historico from './pages/Historico'
import Producao from './pages/Producao'
import Estoque from './pages/Estoque'
import Materiais from './pages/Materiais'
import Produtos from './pages/Produtos'
import MainLayout from './layouts/MainLayout'
import Dashboard from './pages/Dashboard'
import Login from './pages/Login'
import { clearCredentials } from './services/api'

import './App.css'

function Placeholder({ title }) {
  return (
    <section className="placeholder-page">
      <h1>{title}</h1>
      <p>Esta funcionalidade está em desenvolvimento.</p>
    </section>
  )
}

export default function App() {
  const [user, setUser] = useState(null)

  function handleLogin(username) {
    setUser(username)
  }

  function handleLogout() {
    clearCredentials()
    setUser(null)
  }

  return (
    <BrowserRouter>
      <Routes>

        <Route
          path="/login"
          element={
            user
              ? <Navigate to="/" replace />
              : <Login onLogin={handleLogin} />
          }
        />

        <Route
          element={
            user
              ? <MainLayout
                  user={user}
                  onLogout={handleLogout}
                />
              : <Navigate to="/login" replace />
          }
        >

        <Route index element={<Dashboard />} />

         <Route path="produtos" element={<Produtos />} />

         <Route path="materiais" element={<Materiais />} />

         <Route path="estoque" element={<Estoque />} />

        <Route path="producao" element={<Producao />} />

        <Route path="historico" element={<Historico />} />

          <Route
            path="summit-ai"
            element={<Placeholder title="Summit AI" />}
          />

        </Route>

        <Route
          path="*"
          element={<Navigate to="/" replace />}
        />

      </Routes>
    </BrowserRouter>
  )
}

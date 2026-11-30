
import { useState } from 'react'
import { UserRound, Lock, Eye, EyeOff, ArrowRight } from 'lucide-react'
import api, {
  setCredentials,
  clearCredentials
} from '../services/api'

export default function Login({ onLogin }) {
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [showPassword, setShowPassword] = useState(false)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  async function handleLogin(event) {
    event.preventDefault()

    setLoading(true)
    setError('')

    try {
      setCredentials(username, password)

      await api.get('/production')

      setPassword('')
      onLogin(username)

    } catch (err) {
      clearCredentials()

      if (err.response?.status === 401) {
        setError('Usuário ou senha incorretos.')
      } else if (err.response?.status === 403) {
        setError('Usuário sem permissão de acesso.')
      } else {
        setError('Não foi possível conectar ao servidor.')
      }

    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="login-page">

      <section className="login-brand">

        <img
          src="/icon-512.png"
          alt="Little Summit Studio"
        />

        <h2>Criatividade na produção.</h2>
        <h2>Inteligência na gestão.</h2>

        <p>
          Um novo jeito de organizar,
          produzir e transformar ideias.
        </p>

      </section>

      <section className="login-content">

        <form
          className="login-form"
          onSubmit={handleLogin}
        >

          <span className="login-eyebrow">
            LITTLE SUMMIT STUDIO
          </span>

          <h1>Bem-vindo!</h1>

          <p className="login-description">
            Acesse seu ambiente de gestão.
          </p>

          <label htmlFor="username">Usuário</label>

          <div className="login-input">
            <UserRound size={20} />

            <input
              id="username"
              type="text"
              placeholder="Digite seu usuário"
              value={username}
              onChange={e => setUsername(e.target.value)}
              autoComplete="username"
              required
            />
          </div>

          <label htmlFor="password">Senha</label>

          <div className="login-input">
            <Lock size={20} />

            <input
              id="password"
              type={showPassword ? 'text' : 'password'}
              placeholder="Digite sua senha"
              value={password}
              onChange={e => setPassword(e.target.value)}
              autoComplete="current-password"
              required
            />

            <button
              type="button"
              className="password-toggle"
              aria-label={showPassword ? 'Ocultar senha' : 'Mostrar senha'}
              onClick={() => setShowPassword(!showPassword)}
            >
              {showPassword
                ? <EyeOff size={20} />
                : <Eye size={20} />
              }
            </button>
          </div>

          {error && (
            <div className="login-error" role="alert">
              {error}
            </div>
          )}

          <button
            type="submit"
            className="login-button"
            disabled={loading}
          >
            {loading ? 'Conectando...' : 'Entrar no Studio'}

            {!loading && <ArrowRight size={20} />}
          </button>

          <footer className="login-footer">
            Little Summit Studio © 2026
          </footer>

        </form>

      </section>

    </div>
  )
}

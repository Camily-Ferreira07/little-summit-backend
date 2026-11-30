
import { useEffect, useState, useCallback } from 'react'

import {
  History,
  Search,
  RefreshCw,
  Factory,
  ArrowDownLeft,
  SlidersHorizontal,
  Clock,
  UserRound
} from 'lucide-react'

import { listarHistorico } from '../services/historyService'

const acoes = {
  PRODUCTION: {
    label: 'Produção executada',
    icon: Factory,
    classe: 'audit-production'
  },
  STOCK_IN: {
    label: 'Entrada de estoque',
    icon: ArrowDownLeft,
    classe: 'audit-entry'
  },
  STOCK_ADJUST: {
    label: 'Ajuste de estoque',
    icon: SlidersHorizontal,
    classe: 'audit-adjustment'
  }
}

const entidades = {
  ORDER: 'Ordem de produção',
  MATERIAL: 'Material'
}

export default function Historico() {

  const [registros, setRegistros] = useState([])
  const [busca, setBusca] = useState('')
  const [filtro, setFiltro] = useState('todos')
  const [periodo, setPeriodo] = useState('todos')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const carregarHistorico = useCallback(async () => {

    setLoading(true)
    setError('')

    try {

      const dados = await listarHistorico()
      setRegistros(dados)

    } catch {

      setError('Não foi possível carregar o histórico de auditoria.')

    } finally {

      setLoading(false)

    }

  }, [])

  useEffect(() => {
    carregarHistorico()
  }, [carregarHistorico])

  const hoje = new Date().toDateString()

  const atividadesHoje = registros.filter(
    registro =>
      new Date(registro.createdAt).toDateString() === hoje
  ).length

  const usuariosEnvolvidos = new Set(
    registros.map(registro => registro.userId)
  ).size

  const tiposDisponiveis = [
    ...new Set(registros.map(registro => registro.action))
  ]

  const registrosFiltrados = registros.filter(registro => {

    const termo = busca.toLowerCase().trim()

    const correspondeBusca = [
      registro.description,
      registro.userName,
      registro.username,
      registro.action,
      acoes[registro.action]?.label,
      registro.entity,
      entidades[registro.entity],
      registro.entityId,
      registro.id
    ].some(campo =>
      String(campo ?? '').toLowerCase().includes(termo)
    )

    const correspondeAcao =
      filtro === 'todos' ||
      registro.action === filtro

    const correspondePeriodo =
      periodo === 'todos' ||
      new Date(registro.createdAt).toDateString() === hoje

    return (
      correspondeBusca &&
      correspondeAcao &&
      correspondePeriodo
    )

  })

  return (

    <div className="management-page">

      <section className="management-header">

        <div>

          <span className="eyebrow">
            LITTLE SUMMIT STUDIO
          </span>

          <h1>Histórico e Auditoria</h1>

          <p>
            Acompanhe as atividades realizadas no sistema.
          </p>

        </div>

        <button
          className="refresh-button"
          onClick={carregarHistorico}
          disabled={loading}
        >

          <RefreshCw size={18} />
          Atualizar

        </button>

      </section>

      <section className="management-summary">

        <article className="summary-card">

          <span>Total de registros</span>

          <h2>
            {loading || error ? '—' : registros.length}
          </h2>

        </article>

        <article className="summary-card">

          <span>Atividades de hoje</span>

          <h2>
            {loading || error ? '—' : atividadesHoje}
          </h2>

        </article>

        <article className="summary-card">

          <span>Usuários envolvidos</span>

          <h2>
            {loading || error ? '—' : usuariosEnvolvidos}
          </h2>

        </article>

      </section>

      <section className="management-panel">

        <h2 className="stock-section-title">

          <History size={22} />
          Registro de atividades

        </h2>

        <div className="management-toolbar">

          <div className="search-field">

            <Search size={20} />

            <input
              type="search"
              placeholder="Buscar atividade ou usuário..."
              aria-label="Buscar atividade"
              value={busca}
              onChange={e => setBusca(e.target.value)}
            />

          </div>

          <select
            className="filter-select"
            aria-label="Filtrar ação"
            value={filtro}
            onChange={e => setFiltro(e.target.value)}
          >

            <option value="todos">
              Todas as ações
            </option>

            {tiposDisponiveis.map(tipo => (

              <option key={tipo} value={tipo}>

                {acoes[tipo]?.label || tipo}

              </option>

            ))}

          </select>

          <select
            className="filter-select"
            aria-label="Filtrar período"
            value={periodo}
            onChange={e => setPeriodo(e.target.value)}
          >

            <option value="todos">Todo o período</option>
            <option value="hoje">Hoje</option>

          </select>

        </div>

        {loading ? (

          <p>Carregando histórico...</p>

        ) : error ? (

          <div className="login-error" role="alert">
            {error}
          </div>

        ) : registrosFiltrados.length === 0 ? (

          <div className="empty-state">

            <History size={40} />

            <p>Nenhuma atividade encontrada.</p>

          </div>

        ) : (

          <>

            <p className="audit-count">

              Exibindo {registrosFiltrados.length} de{' '}
              {registros.length} registros

            </p>

            <div className="audit-list">

              {registrosFiltrados.map(registro => {

                const acao = acoes[registro.action] || {
                  label: registro.action,
                  icon: History,
                  classe: 'audit-default'
                }

                const Icone = acao.icon

                return (

                  <article
                    className="audit-item"
                    key={registro.id}
                  >

                    <div className={
                      `audit-icon ${acao.classe}`
                    }>

                      <Icone size={24} />

                    </div>

                    <div className="audit-content">

                      <div className="audit-item-header">

                        <h3>{acao.label}</h3>

                        <span className="audit-id">
                          #{registro.id}
                        </span>

                      </div>

                      <p className="audit-description">

                        {registro.description || 'Sem descrição'}

                      </p>

                      <div className="audit-meta">

                        <span>

                          <UserRound size={14} />

                          {registro.userName}

                          {registro.username
                            ? ` (@${registro.username})`
                            : ''}

                        </span>

                        <span className="audit-entity">

                          {entidades[registro.entity] ||
                            registro.entity}

                          {registro.entityId != null
                            ? ` #${registro.entityId}`
                            : ''}

                        </span>

                      </div>

                    </div>

                    <div className="audit-date">

                      <Clock size={16} />

                      <div>

                        <strong>

                          {new Date(registro.createdAt)
                            .toLocaleDateString('pt-BR')}

                        </strong>

                        <span>

                          {new Date(registro.createdAt)
                            .toLocaleTimeString('pt-BR')}

                        </span>

                      </div>

                    </div>

                  </article>

                )

              })}

            </div>

          </>

        )}

      </section>

    </div>

  )

}

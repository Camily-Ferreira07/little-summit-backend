
import { useEffect, useState } from 'react'
import { Boxes, Search, RefreshCw } from 'lucide-react'
import { listarMateriais } from '../services/materialService'

export default function Materiais() {

  const [materiais, setMateriais] = useState([])
  const [busca, setBusca] = useState('')
  const [filtro, setFiltro] = useState('todos')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  async function carregarMateriais() {
    setLoading(true)
    setError('')

    try {
      const dados = await listarMateriais()
      setMateriais(dados)
    } catch {
      setError('Não foi possível carregar os materiais.')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    carregarMateriais()
  }, [])

  const criticos = materiais.filter(m => m.lowStock)
  const disponiveis = materiais.filter(m => !m.lowStock)

  const materiaisFiltrados = materiais.filter(material => {

    const correspondeBusca = material.name
      .toLowerCase()
      .includes(busca.toLowerCase().trim())

    const correspondeFiltro =
      filtro === 'todos' ||
      (filtro === 'normal' && !material.lowStock) ||
      (filtro === 'critico' && material.lowStock)

    return correspondeBusca && correspondeFiltro
  })

  function formatarQuantidade(valor) {
    return Number(valor).toLocaleString('pt-BR', {
      maximumFractionDigits: 2
    })
  }

  return (
    <div className="management-page">

      <section className="management-header">
        <div>
          <span className="eyebrow">
            LITTLE SUMMIT STUDIO
          </span>

          <h1>Materiais</h1>

          <p>
            Acompanhe os materiais e a disponibilidade
            dos insumos do Studio.
          </p>
        </div>

        <button
          className="refresh-button"
          onClick={carregarMateriais}
          disabled={loading}
        >
          <RefreshCw size={18} />
          Atualizar
        </button>
      </section>

      <section className="management-summary">

        <article className="summary-card">
          <span>Total de materiais</span>
          <h2>
            {loading || error ? '—' : materiais.length}
          </h2>
        </article>

        <article className="summary-card">
          <span>Estoque normal</span>
          <h2>
            {loading || error ? '—' : disponiveis.length}
          </h2>
        </article>

        <article className="summary-card">
          <span>Estoque crítico</span>
          <h2>
            {loading || error ? '—' : criticos.length}
          </h2>
        </article>

      </section>

      <section className="management-panel">

        <div className="management-toolbar">

          <div className="search-field">
            <Search size={20} />

            <input
              type="search"
              placeholder="Buscar material..."
              aria-label="Buscar material"
              value={busca}
              onChange={e => setBusca(e.target.value)}
            />
          </div>

          <select
            className="filter-select"
            aria-label="Filtrar situação do estoque"
            value={filtro}
            onChange={e => setFiltro(e.target.value)}
          >
            <option value="todos">
              Todos os materiais
            </option>

            <option value="normal">
              Estoque normal
            </option>

            <option value="critico">
              Estoque crítico
            </option>
          </select>

        </div>

        {loading ? (
          <p>Carregando materiais...</p>
        ) : error ? (
          <div className="login-error" role="alert">
            {error}
          </div>
        ) : materiaisFiltrados.length === 0 ? (
          <div className="empty-state">
            <Boxes size={40} />
            <p>Nenhum material encontrado.</p>
          </div>
        ) : (

          <div className="table-wrapper">

            <table className="management-table">

              <thead>
                <tr>
                  <th>ID</th>
                  <th>Material</th>
                  <th>Unidade</th>
                  <th>Quantidade atual</th>
                  <th>Quantidade mínima</th>
                  <th>Situação</th>
                  <th>Atualização</th>
                </tr>
              </thead>

              <tbody>

                {materiaisFiltrados.map(material => (
                  <tr key={material.id}>

                    <td>#{material.id}</td>

                    <td>
                      <strong>{material.name}</strong>
                    </td>

                    <td>{material.unit}</td>

                    <td>
                      {formatarQuantidade(
                        material.currentQuantity
                      )}
                    </td>

                    <td>
                      {formatarQuantidade(
                        material.minimumQuantity
                      )}
                    </td>

                    <td>
                      <span className={
                        material.lowStock
                          ? 'status-inactive'
                          : 'status-active'
                      }>
                        {material.lowStock
                          ? 'Crítico'
                          : 'Normal'}
                      </span>
                    </td>

                    <td>
                      {material.updatedAt
                        ? new Date(material.updatedAt)
                            .toLocaleDateString('pt-BR')
                        : '—'}
                    </td>

                  </tr>
                ))}

              </tbody>

            </table>

          </div>
        )}

      </section>

    </div>
  )
}

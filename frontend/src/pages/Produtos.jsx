
import { useEffect, useState } from 'react'
import { Package, Search, RefreshCw } from 'lucide-react'
import { listarProdutos } from '../services/productService'

export default function Produtos() {

  const [produtos, setProdutos] = useState([])
  const [busca, setBusca] = useState('')
  const [filtro, setFiltro] = useState('todos')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  async function carregarProdutos() {
    setLoading(true)
    setError('')

    try {
      const dados = await listarProdutos()
      setProdutos(dados)
    } catch {
      setError('Não foi possível carregar os produtos.')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    carregarProdutos()
  }, [])

  const produtosFiltrados = produtos.filter(produto => {

    const termo = busca.toLowerCase().trim()

    const correspondeBusca =
      produto.name.toLowerCase().includes(termo) ||
      (produto.description || '').toLowerCase().includes(termo)

    const correspondeFiltro =
      filtro === 'todos' ||
      (filtro === 'ativos' && produto.active) ||
      (filtro === 'inativos' && !produto.active)

    return correspondeBusca && correspondeFiltro
  })

  return (
    <div className="management-page">

      <section className="management-header">
        <div>
          <span className="eyebrow">
            LITTLE SUMMIT STUDIO
          </span>

          <h1>Produtos</h1>

          <p>
            Consulte os produtos cadastrados no Studio.
          </p>
        </div>

        <button
          className="refresh-button"
          onClick={carregarProdutos}
          disabled={loading}
        >
          <RefreshCw size={18} />
          Atualizar
        </button>
      </section>

      <section className="management-summary">

        <article className="summary-card">
          <span>Total de produtos</span>
          <h2>{loading || error ? '—' : produtos.length}</h2>
        </article>

        <article className="summary-card">
          <span>Produtos ativos</span>
          <h2>
            {loading || error ? '—' :
              produtos.filter(p => p.active).length}
          </h2>
        </article>

        <article className="summary-card">
          <span>Produtos inativos</span>
          <h2>
            {loading || error ? '—' :
              produtos.filter(p => !p.active).length}
          </h2>
        </article>

      </section>

      <section className="management-panel">

        <div className="management-toolbar">

          <div className="search-field">
            <Search size={20} />

            <input
              type="search"
              placeholder="Buscar produto..."
              aria-label="Buscar produto"
              value={busca}
              onChange={e => setBusca(e.target.value)}
            />
          </div>

          <select
            className="filter-select"
            aria-label="Filtrar situação"
            value={filtro}
            onChange={e => setFiltro(e.target.value)}
          >
            <option value="todos">Todos os produtos</option>
            <option value="ativos">Ativos</option>
            <option value="inativos">Inativos</option>
          </select>

        </div>

        {loading ? (
          <p>Carregando produtos...</p>
        ) : error ? (
          <div className="login-error" role="alert">
            {error}
          </div>
        ) : produtosFiltrados.length === 0 ? (
          <div className="empty-state">
            <Package size={40} />
            <p>Nenhum produto encontrado.</p>
          </div>
        ) : (

          <div className="table-wrapper">

            <table className="management-table">

              <thead>
                <tr>
                  <th>ID</th>
                  <th>Produto</th>
                  <th>Descrição</th>
                  <th>Situação</th>
                  <th>Cadastro</th>
                </tr>
              </thead>

              <tbody>

                {produtosFiltrados.map(produto => (
                  <tr key={produto.id}>

                    <td>#{produto.id}</td>

                    <td>
                      <strong>{produto.name}</strong>
                    </td>

                    <td>
                      {produto.description || 'Sem descrição'}
                    </td>

                    <td>
                      <span className={
                        produto.active
                          ? 'status-active'
                          : 'status-inactive'
                      }>
                        {produto.active ? 'Ativo' : 'Inativo'}
                      </span>
                    </td>

                    <td>
                      {produto.createdAt
                        ? new Date(produto.createdAt)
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

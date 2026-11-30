
import { useEffect, useState, useCallback } from 'react'
import {
  Factory,
  Calculator,
  Play,
  RefreshCw,
  CheckCircle2,
  AlertTriangle,
  History
} from 'lucide-react'

import { listarProdutosAtivos } from '../services/productService'

import {
  listarProducoes,
  simularProducao,
  executarProducao
} from '../services/productionService'

function formatar(valor) {
  return Number(valor).toLocaleString('pt-BR', {
    maximumFractionDigits: 2
  })
}

export default function Producao() {

  const [produtos, setProdutos] = useState([])
  const [ordens, setOrdens] = useState([])

  const [produtoId, setProdutoId] = useState('')
  const [quantidade, setQuantidade] = useState('1')
  const [simulacao, setSimulacao] = useState(null)

  const [loading, setLoading] = useState(true)
  const [simulando, setSimulando] = useState(false)
  const [executando, setExecutando] = useState(false)

  const [error, setError] = useState('')
  const [erroOperacao, setErroOperacao] = useState('')
  const [sucesso, setSucesso] = useState('')

  const carregarDados = useCallback(async () => {

    setLoading(true)
    setError('')
    setSimulacao(null)

    try {

      const [dadosProdutos, dadosOrdens] =
        await Promise.all([
          listarProdutosAtivos(),
          listarProducoes()
        ])

      setProdutos(dadosProdutos)
      setOrdens(dadosOrdens)

    } catch {

      setError('Não foi possível carregar os dados de produção.')

    } finally {

      setLoading(false)

    }

  }, [])

  useEffect(() => {
    carregarDados()
  }, [carregarDados])

  const valor = Number(quantidade)

  const quantidadeValida =
    /^\d+$/.test(quantidade) &&
    Number.isInteger(valor) &&
    valor >= 1 &&
    valor <= 2147483647

  const ocupado = loading || simulando || executando

  const concluidas = ordens.filter(
    ordem => ordem.completedAt != null
  )

  const unidadesProduzidas = concluidas.reduce(
    (total, ordem) => total + Number(ordem.quantity),
    0
  )

  function limparSimulacao() {
    setSimulacao(null)
    setErroOperacao('')
    setSucesso('')
  }

  async function simular(event) {

    event.preventDefault()

    if (ocupado || error) return

    limparSimulacao()

    if (!produtoId || !quantidadeValida) {
      setErroOperacao('Selecione um produto e uma quantidade válida.')
      return
    }

    setSimulando(true)

    try {

      const resultado = await simularProducao(
        Number(produtoId),
        valor
      )

      setSimulacao(resultado)

    } catch (err) {

      const mensagem = err.response?.data?.message

      setErroOperacao(
        typeof mensagem === 'string'
          ? mensagem
          : 'Não foi possível simular a produção.'
      )

    } finally {

      setSimulando(false)

    }

  }

  async function executar() {

    if (
      ocupado ||
      error ||
      !simulacao?.feasible ||
      Number(produtoId) !== simulacao.productId ||
      valor !== simulacao.quantity
    ) return

    const confirmado = window.confirm(
      `Confirmar ordem de produção?\n\n` +
      `Produto: ${simulacao.productName}\n` +
      `Quantidade: ${simulacao.quantity}\n\n` +
      `Os materiais necessários serão descontados do estoque.`
    )

    if (!confirmado) return

    setExecutando(true)
    setErroOperacao('')
    setSucesso('')

    try {

      const ordem = await executarProducao(
        Number(produtoId),
        valor
      )

      setSucesso(
        `Ordem #${ordem.id} executada com sucesso!`
      )

      setSimulacao(null)
      setQuantidade('1')

      await carregarDados()

    } catch (err) {

      const mensagem = err.response?.data?.message

      setErroOperacao(
        typeof mensagem === 'string'
          ? mensagem
          : 'Não foi possível confirmar a execução. Consulte o histórico antes de tentar novamente.'
      )

      setSimulacao(null)

    } finally {

      setExecutando(false)

    }

  }

  return (

    <div className="management-page">

      <section className="management-header">

        <div>

          <span className="eyebrow">
            LITTLE SUMMIT STUDIO
          </span>

          <h1>Produção</h1>

          <p>
            Planeje, simule e execute as produções do Studio.
          </p>

        </div>

        <button
          className="refresh-button"
          onClick={carregarDados}
          disabled={ocupado}
        >
          <RefreshCw size={18} />
          Atualizar
        </button>

      </section>

      {error && (
        <div className="login-error" role="alert">
          {error}
        </div>
      )}

      <section className="management-summary">

        <article className="summary-card">
          <span>Ordens registradas</span>
          <h2>
            {loading || error ? '—' : ordens.length}
          </h2>
        </article>

        <article className="summary-card">
          <span>Produções concluídas</span>
          <h2>
            {loading || error ? '—' : concluidas.length}
          </h2>
        </article>

        <article className="summary-card">
          <span>Unidades produzidas</span>
          <h2>
            {loading || error ? '—' : unidadesProduzidas}
          </h2>
        </article>

      </section>

      <section className="management-panel">

        <h2 className="stock-section-title">
          <Factory size={22} />
          Nova ordem de produção
        </h2>

        <form className="stock-form" onSubmit={simular}>

          <fieldset disabled={ocupado || Boolean(error)}>

            <div className="stock-form-grid">

              <div className="stock-field">

                <label htmlFor="production-product">
                  Produto
                </label>

                <select
                  id="production-product"
                  value={produtoId}
                  onChange={e => {
                    setProdutoId(e.target.value)
                    limparSimulacao()
                  }}
                  required
                >

                  <option value="">
                    Selecione um produto
                  </option>

                  {produtos.map(produto => (

                    <option
                      key={produto.id}
                      value={produto.id}
                    >
                      {produto.name}
                    </option>

                  ))}

                </select>

              </div>

              <div className="stock-field">

                <label htmlFor="production-quantity">
                  Quantidade a produzir
                </label>

                <input
                  id="production-quantity"
                  type="number"
                  min="1"
                  max="2147483647"
                  step="1"
                  value={quantidade}
                  onChange={e => {
                    setQuantidade(e.target.value)
                    limparSimulacao()
                  }}
                  required
                />

              </div>

            </div>

            <p className="stock-help">
              Simule a produção para verificar se existem
              materiais suficientes em estoque.
              A simulação não altera os saldos.
            </p>

            <button
              type="submit"
              className="refresh-button stock-submit"
              disabled={
                ocupado ||
                Boolean(error) ||
                !produtoId ||
                !quantidadeValida
              }
            >

              <Calculator size={18} />

              {simulando
                ? 'Simulando...'
                : 'Simular produção'}

            </button>

          </fieldset>

        </form>

        {erroOperacao && (

          <div
            className="login-error production-message"
            role="alert"
          >
            {erroOperacao}
          </div>

        )}

        {sucesso && (

          <div
            className="stock-success production-message"
            role="status"
          >
            {sucesso}
          </div>

        )}

      </section>

      {simulacao && (

        <section className="management-panel">

          <h2 className="stock-section-title">
            <Calculator size={22} />
            Resultado da simulação
          </h2>

          <div className={
            `production-result ${
              simulacao.feasible
                ? 'production-feasible'
                : 'production-infeasible'
            }`
          }>

            {simulacao.feasible
              ? <CheckCircle2 size={32} />
              : <AlertTriangle size={32} />}

            <div>

              <h3>
                {simulacao.feasible
                  ? 'Produção viável'
                  : 'Produção inviável'}
              </h3>

              <p>
                {simulacao.feasible
                  ? 'Todos os materiais necessários estão disponíveis.'
                  : 'Não há materiais suficientes para esta produção.'}
              </p>

            </div>

          </div>

          <div className="production-details">

            <strong>{simulacao.productName}</strong>

            <span>
              Quantidade: {simulacao.quantity} unidades
            </span>

          </div>

          <div className="table-wrapper">

            <table className="management-table">

              <thead>
                <tr>
                  <th>Material</th>
                  <th>Necessário</th>
                  <th>Disponível</th>
                  <th>Faltante</th>
                  <th>Situação</th>
                </tr>
              </thead>

              <tbody>

                {simulacao.materials.map(material => (

                  <tr key={material.materialId}>

                    <td>
                      <strong>{material.materialName}</strong>
                    </td>

                    <td>
                      {formatar(material.required)}{' '}
                      {material.unit}
                    </td>

                    <td>
                      {formatar(material.available)}{' '}
                      {material.unit}
                    </td>

                    <td className={
                      material.sufficient
                        ? ''
                        : 'production-missing'
                    }>
                      {formatar(material.missing)}{' '}
                      {material.unit}
                    </td>

                    <td>

                      <span className={
                        material.sufficient
                          ? 'status-active'
                          : 'status-inactive'
                      }>

                        {material.sufficient
                          ? 'Suficiente'
                          : 'Insuficiente'}

                      </span>

                    </td>

                  </tr>

                ))}

              </tbody>

            </table>

          </div>

          <div className="production-actions">

            <p className="stock-help">
              A disponibilidade será validada novamente
              pelo backend durante a execução.
            </p>

            <button
              type="button"
              className="refresh-button"
              onClick={executar}
              disabled={
                ocupado ||
                Boolean(error) ||
                !simulacao.feasible
              }
            >

              <Play size={18} />

              {executando
                ? 'Executando...'
                : 'Executar produção'}

            </button>

          </div>

        </section>

      )}

      <section className="management-panel">

        <h2 className="stock-section-title">
          <History size={22} />
          Histórico de produção
        </h2>

        {loading ? (

          <p>Carregando ordens de produção...</p>

        ) : error ? (

          <p>Atualize os dados para consultar as ordens.</p>

        ) : ordens.length === 0 ? (

          <div className="empty-state">
            <Factory size={40} />
            <p>Nenhuma ordem de produção encontrada.</p>
          </div>

        ) : (

          <div className="table-wrapper">

            <table className="management-table">

              <thead>

                <tr>
                  <th>Ordem</th>
                  <th>Produto</th>
                  <th>Quantidade</th>
                  <th>Responsável</th>
                  <th>Situação</th>
                  <th>Criação</th>
                  <th>Conclusão</th>
                </tr>

              </thead>

              <tbody>

                {ordens.map(ordem => (

                  <tr key={ordem.id}>

                    <td>#{ordem.id}</td>

                    <td>
                      <strong>{ordem.productName}</strong>
                    </td>

                    <td>{ordem.quantity}</td>

                    <td>{ordem.userName}</td>

                    <td>

                      <span className={
                        ordem.completedAt
                          ? 'status-active'
                          : 'movement-badge movement-adjustment'
                      }>

                        {ordem.completedAt
                          ? 'Concluída'
                          : ordem.status}

                      </span>

                    </td>

                    <td>
                      {new Date(ordem.createdAt)
                        .toLocaleString('pt-BR')}
                    </td>

                    <td>

                      {ordem.completedAt
                        ? new Date(ordem.completedAt)
                            .toLocaleString('pt-BR')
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

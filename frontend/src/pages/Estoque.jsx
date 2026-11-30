
import { useEffect, useState, useCallback } from 'react'
import {
  Warehouse,
  Search,
  RefreshCw,
  ArrowRight,
  Plus
} from 'lucide-react'

import { listarMateriais } from '../services/materialService'

import {
  listarMovimentacoes,
  registrarMovimentacao
} from '../services/stockMovementService'

const tipos = {
  IN: 'Entrada',
  OUT: 'Saída',
  ADJUSTMENT: 'Ajuste'
}

function formatar(valor) {
  return Number(valor).toLocaleString('pt-BR', {
    maximumFractionDigits: 2
  })
}

export default function Estoque() {

  const [materiais, setMateriais] = useState([])
  const [movimentacoes, setMovimentacoes] = useState([])

  const [materialId, setMaterialId] = useState('')
  const [tipo, setTipo] = useState('IN')
  const [quantidade, setQuantidade] = useState('')
  const [observacao, setObservacao] = useState('')

  const [busca, setBusca] = useState('')
  const [filtro, setFiltro] = useState('todos')

  const [loading, setLoading] = useState(true)
  const [salvando, setSalvando] = useState(false)

  const [error, setError] = useState('')
  const [erroFormulario, setErroFormulario] = useState('')
  const [sucesso, setSucesso] = useState('')

  const carregarDados = useCallback(async () => {

    setLoading(true)
    setError('')

    try {

      const [dadosMateriais, dadosMovimentacoes] =
        await Promise.all([
          listarMateriais(),
          listarMovimentacoes()
        ])

      setMateriais(dadosMateriais)
      setMovimentacoes(dadosMovimentacoes)

    } catch {

      setError('Não foi possível atualizar os dados do estoque.')

    } finally {

      setLoading(false)

    }

  }, [])

  useEffect(() => {
    carregarDados()
  }, [carregarDados])

  const materialSelecionado = materiais.find(
    material => String(material.id) === materialId
  )

  const saldoAtual = Number(
    materialSelecionado?.currentQuantity ?? 0
  )

  const valor = Number(quantidade)

  const novoSaldo = tipo === 'IN'
    ? saldoAtual + valor
    : valor

  const quantidadeValida =
    /^\d{1,8}(\.\d{1,2})?$/.test(quantidade) &&
    Number.isFinite(valor) &&
    valor >= 0 &&
    (tipo !== 'IN' || valor > 0) &&
    (tipo !== 'ADJUSTMENT' || valor !== saldoAtual)

  const entradas = movimentacoes.filter(
    movimento => movimento.type === 'IN'
  ).length

  const saidas = movimentacoes.filter(
    movimento => movimento.type === 'OUT'
  ).length

  const ajustes = movimentacoes.filter(
    movimento => movimento.type === 'ADJUSTMENT'
  ).length

  const movimentacoesFiltradas = movimentacoes.filter(
    movimento => {

      const correspondeBusca = [
        movimento.materialName,
        movimento.userName,
        movimento.notes
      ].some(campo =>
        String(campo ?? '')
          .toLowerCase()
          .includes(busca.toLowerCase().trim())
      )

      const correspondeFiltro =
        filtro === 'todos' ||
        movimento.type === filtro

      return correspondeBusca && correspondeFiltro
    }
  )

  async function registrar(event) {

    event.preventDefault()

    if (salvando || loading || error) return

    setErroFormulario('')
    setSucesso('')

    if (!materialSelecionado) {
      setErroFormulario('Selecione um material.')
      return
    }

    if (!quantidadeValida) {
      setErroFormulario(
        'Informe uma quantidade válida e diferente do saldo atual em caso de ajuste.'
      )
      return
    }

    const confirmado = window.confirm(
      `Confirmar ${tipos[tipo].toLowerCase()} de estoque?\n\n` +
      `Material: ${materialSelecionado.name}\n` +
      `Saldo atual consultado: ${formatar(saldoAtual)}\n` +
      `Novo saldo estimado: ${formatar(novoSaldo)}`
    )

    if (!confirmado) return

    setSalvando(true)

    try {

      await registrarMovimentacao({
        materialId: Number(materialId),
        type: tipo,
        quantity: valor,
        notes: observacao.trim() || null
      })

      setSucesso('Movimentação registrada com sucesso!')

      setQuantidade('')
      setObservacao('')

      await carregarDados()

    } catch (err) {

      const mensagem = err.response?.data?.message

      setErroFormulario(
        typeof mensagem === 'string'
          ? mensagem
          : 'Não foi possível confirmar o registro. Atualize o histórico antes de tentar novamente.'
      )

    } finally {

      setSalvando(false)

    }
  }

  return (

    <div className="management-page">

      <section className="management-header">

        <div>
          <span className="eyebrow">
            LITTLE SUMMIT STUDIO
          </span>

          <h1>Estoque</h1>

          <p>
            Gerencie as movimentações de materiais do Studio.
          </p>
        </div>

        <button
          className="refresh-button"
          onClick={carregarDados}
          disabled={loading || salvando}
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
          <span>Entradas registradas</span>
          <h2>{loading || error ? '—' : entradas}</h2>
        </article>

        <article className="summary-card">
          <span>Saídas registradas</span>
          <h2>{loading || error ? '—' : saidas}</h2>
        </article>

        <article className="summary-card">
          <span>Ajustes realizados</span>
          <h2>{loading || error ? '—' : ajustes}</h2>
        </article>

      </section>

      <section className="management-panel">

        <h2 className="stock-section-title">
          <Plus size={22} />
          Nova movimentação
        </h2>

        <form className="stock-form" onSubmit={registrar}>

          <fieldset disabled={loading || salvando || Boolean(error)}>

            <div className="stock-form-grid">

              <div className="stock-field">

                <label htmlFor="stock-material">
                  Material
                </label>

                <select
                  id="stock-material"
                  value={materialId}
                  onChange={e => setMaterialId(e.target.value)}
                  required
                >
                  <option value="">
                    Selecione um material
                  </option>

                  {materiais.map(material => (
                    <option
                      key={material.id}
                      value={material.id}
                    >
                      {material.name}
                    </option>
                  ))}

                </select>

              </div>

              <div className="stock-field">

                <label htmlFor="stock-type">
                  Tipo de movimentação
                </label>

                <select
                  id="stock-type"
                  value={tipo}
                  onChange={e => setTipo(e.target.value)}
                >
                  <option value="IN">
                    Entrada de estoque
                  </option>

                  <option value="ADJUSTMENT">
                    Ajuste de estoque
                  </option>

                </select>

              </div>

              <div className="stock-field">

                <label htmlFor="stock-quantity">
                  {tipo === 'IN'
                    ? 'Quantidade de entrada'
                    : 'Novo saldo do estoque'}
                </label>

                <input
                  id="stock-quantity"
                  type="number"
                  min={tipo === 'IN' ? '0.01' : '0'}
                  max="99999999.99"
                  step="0.01"
                  placeholder="0,00"
                  value={quantidade}
                  onChange={e => setQuantidade(e.target.value)}
                  required
                />

              </div>

              <div className="stock-field">

                <label htmlFor="stock-unit">
                  Unidade de medida
                </label>

                <input
                  id="stock-unit"
                  value={materialSelecionado?.unit || '—'}
                  readOnly
                />

              </div>

            </div>

            {materialSelecionado && (

              <div className="stock-preview">

                <div>
                  <span>Saldo atual consultado</span>

                  <h2>
                    {formatar(saldoAtual)}{' '}
                    {materialSelecionado.unit}
                  </h2>
                </div>

                <ArrowRight size={26} />

                <div>
                  <span>Novo saldo estimado</span>

                  <h2>
                    {quantidadeValida
                      ? `${formatar(novoSaldo)} ${materialSelecionado.unit}`
                      : '—'}
                  </h2>
                </div>

              </div>

            )}

            <p className="stock-help">

              {tipo === 'IN'
                ? 'A quantidade será somada ao estoque atual.'
                : 'Atenção: o valor informado substituirá o saldo atual do material.'}

            </p>

            <div className="stock-field">

              <label htmlFor="stock-notes">
                Observação (opcional)
              </label>

              <textarea
                id="stock-notes"
                rows={3}
                maxLength={255}
                placeholder="Descreva o motivo da movimentação..."
                value={observacao}
                onChange={e => setObservacao(e.target.value)}
              />

              <small>
                {observacao.length}/255 caracteres
              </small>

            </div>

            {erroFormulario && (
              <div className="login-error" role="alert">
                {erroFormulario}
              </div>
            )}

            {sucesso && (
              <div className="stock-success" role="status">
                {sucesso}
              </div>
            )}

            <button
              type="submit"
              className="refresh-button stock-submit"
              disabled={
                salvando ||
                loading ||
                Boolean(error) ||
                !materialSelecionado ||
                !quantidadeValida
              }
            >
              <Plus size={18} />

              {salvando
                ? 'Registrando...'
                : 'Registrar movimentação'}
            </button>

          </fieldset>

        </form>

      </section>

      <section className="management-panel">

        <h2 className="stock-section-title">
          <Warehouse size={22} />
          Histórico de movimentações
        </h2>

        <div className="management-toolbar">

          <div className="search-field">

            <Search size={20} />

            <input
              type="search"
              placeholder="Buscar movimentação..."
              aria-label="Buscar movimentação"
              value={busca}
              onChange={e => setBusca(e.target.value)}
            />

          </div>

          <select
            className="filter-select"
            aria-label="Filtrar movimentações"
            value={filtro}
            onChange={e => setFiltro(e.target.value)}
          >
            <option value="todos">Todas</option>
            <option value="IN">Entradas</option>
            <option value="OUT">Saídas</option>
            <option value="ADJUSTMENT">Ajustes</option>
          </select>

        </div>

        {loading ? (

          <p>Carregando movimentações...</p>

        ) : error ? (

          <p>Atualize os dados para consultar o histórico.</p>

        ) : movimentacoesFiltradas.length === 0 ? (

          <div className="empty-state">
            <Warehouse size={40} />
            <p>Nenhuma movimentação encontrada.</p>
          </div>

        ) : (

          <div className="table-wrapper">

            <table className="management-table">

              <thead>
                <tr>
                  <th>ID</th>
                  <th>Material</th>
                  <th>Tipo</th>
                  <th>Quantidade</th>
                  <th>Responsável</th>
                  <th>Ordem</th>
                  <th>Observação</th>
                  <th>Data e hora</th>
                </tr>
              </thead>

              <tbody>

                {movimentacoesFiltradas.map(movimento => (

                  <tr key={movimento.id}>

                    <td>#{movimento.id}</td>

                    <td>
                      <strong>{movimento.materialName}</strong>
                    </td>

                    <td>
                      <span className={
                        `movement-badge movement-${movimento.type.toLowerCase()}`
                      }>
                        {tipos[movimento.type] || movimento.type}
                      </span>
                    </td>

                    <td>
                      {formatar(movimento.quantity)}{' '}
                      {movimento.unit}
                    </td>

                    <td>{movimento.userName}</td>

                    <td>
                      {movimento.productionOrderId
                        ? `#${movimento.productionOrderId}`
                        : '—'}
                    </td>

                    <td>{movimento.notes || '—'}</td>

                    <td>
                      {new Date(movimento.occurredAt)
                        .toLocaleString('pt-BR')}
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

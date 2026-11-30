
import { useEffect, useState } from 'react'

import {
  Package,
  Boxes,
  Factory,
  AlertTriangle,
  Sparkles,
  ArrowUpRight
} from 'lucide-react'

import {
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  ResponsiveContainer,
  PieChart,
  Pie,
  Cell
} from 'recharts'

import { Link } from 'react-router-dom'

import { listarProducoes } from '../services/productionService'
import { listarProdutos } from '../services/productService'
import { listarMateriais } from '../services/materialService'

const colors = ['#9EAD71', '#E48B99']

function gerarDadosMensais(producoes) {
  const agora = new Date()
  const meses = []

  for (let i = 5; i >= 0; i--) {
    const data = new Date(
      agora.getFullYear(),
      agora.getMonth() - i,
      1
    )

    const ano = data.getFullYear()
    const mes = String(data.getMonth() + 1).padStart(2, '0')
    const chave = `${ano}-${mes}`

    const total = producoes.filter(producao =>
      producao.completedAt?.startsWith(chave)
    ).length

    meses.push({
      month: data.toLocaleDateString('pt-BR', {
        month: 'short'
      }).replace('.', ''),
      total
    })
  }

  return meses
}

export default function Dashboard() {

  const [produtos, setProdutos] = useState([])
  const [materiais, setMateriais] = useState([])
  const [producoes, setProducoes] = useState([])

  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let ativo = true

    async function carregarDados() {
      try {
        const [
          dadosProdutos,
          dadosMateriais,
          dadosProducoes
        ] = await Promise.all([
          listarProdutos(),
          listarMateriais(),
          listarProducoes()
        ])

        if (ativo) {
          setProdutos(dadosProdutos)
          setMateriais(dadosMateriais)
          setProducoes(dadosProducoes)
        }

      } catch {
        if (ativo) {
          setError(
            'Não foi possível carregar os dados do Dashboard.'
          )
        }

      } finally {
        if (ativo) {
          setLoading(false)
        }
      }
    }

    carregarDados()

    return () => {
      ativo = false
    }
  }, [])

  const producoesConcluidas = producoes.filter(
    producao => producao.completedAt != null
  )

  const materiaisCriticos = materiais.filter(
    material => material.lowStock
  )

  const materiaisDisponiveis = materiais.filter(
    material => !material.lowStock
  )

  const productionData = gerarDadosMensais(
    producoesConcluidas
  )

  const stockData = [
    {
      name: 'Estoque normal',
      value: materiaisDisponiveis.length
    },
    {
      name: 'Estoque crítico',
      value: materiaisCriticos.length
    }
  ]

  function exibirValor(valor) {
    if (loading) return '...'
    if (error) return '—'
    return valor
  }

  const indicators = [
    {
      title: 'Produtos cadastrados',
      value: exibirValor(produtos.length),
      icon: Package,
      color: 'pink'
    },
    {
      title: 'Materiais cadastrados',
      value: exibirValor(materiais.length),
      icon: Boxes,
      color: 'green'
    },
    {
      title: 'Produções realizadas',
      value: exibirValor(producoesConcluidas.length),
      icon: Factory,
      color: 'wine'
    },
    {
      title: 'Estoque crítico',
      value: exibirValor(materiaisCriticos.length),
      icon: AlertTriangle,
      color: 'cream'
    }
  ]

  return (
    <div className="dashboard">

      <section className="welcome-banner">
        <div>
          <span className="eyebrow">
            LITTLE SUMMIT STUDIO
          </span>

          <h1>Bem-vindo ao seu Studio!</h1>

          <p>
            Criatividade na produção.
            Inteligência na gestão.
          </p>
        </div>

        <img
          src="/icon-512.png"
          alt="Little Summit Studio"
        />
      </section>

      <section className="dashboard-heading">
        <h2>Visão geral</h2>

        <p>
          Acompanhe os principais indicadores do Studio.
        </p>

        <small>
          {loading
            ? 'Carregando dados do sistema...'
            : error
              ? 'Falha na consulta à API'
              : 'Dados integrados à API'}
        </small>
      </section>

      {error && (
        <div className="login-error" role="alert">
          {error}
        </div>
      )}

      <section className="indicators-grid">

        {indicators.map(({
          title,
          value,
          icon: Icon,
          color
        }) => (

          <article
            key={title}
            className={`indicator-card ${color}`}
          >

            <div className="indicator-icon">
              <Icon size={24} />
            </div>

            <span>{title}</span>

            <h2>{value}</h2>

            <small className="data-label">
              {loading
                ? 'Carregando'
                : error
                  ? 'Indisponível'
                  : 'Dados reais'}
            </small>

          </article>
        ))}

      </section>

      <section className="charts-grid">

        <article className="chart-card">

          <h3>Produção mensal</h3>

          <p>
            Ordens concluídas nos últimos seis meses
          </p>

          {loading ? (
            <p>Carregando gráfico...</p>
          ) : error ? (
            <p>Dados indisponíveis.</p>
          ) : (

            <ResponsiveContainer
              width="100%"
              height={260}
            >

              <BarChart data={productionData}>

                <CartesianGrid
                  strokeDasharray="3 3"
                  vertical={false}
                />

                <XAxis dataKey="month" />

                <YAxis allowDecimals={false} />

                <Tooltip />

                <Bar
                  dataKey="total"
                  name="Produções concluídas"
                  fill="#721518"
                  radius={[8, 8, 0, 0]}
                />

              </BarChart>

            </ResponsiveContainer>
          )}

        </article>

        <article className="chart-card">

          <h3>Situação do estoque</h3>

          <p>
            Disponibilidade de materiais cadastrados
          </p>

          {loading ? (
            <p>Carregando gráfico...</p>
          ) : error ? (
            <p>Dados indisponíveis.</p>
          ) : materiais.length === 0 ? (
            <p>Nenhum material cadastrado.</p>
          ) : (

            <>
              <ResponsiveContainer
                width="100%"
                height={220}
              >

                <PieChart>

                  <Pie
                    data={stockData}
                    dataKey="value"
                    nameKey="name"
                    innerRadius={55}
                    outerRadius={85}
                    paddingAngle={5}
                  >

                    {stockData.map((item, index) => (
                      <Cell
                        key={item.name}
                        fill={colors[index]}
                      />
                    ))}

                  </Pie>

                  <Tooltip />

                </PieChart>

              </ResponsiveContainer>

              <div className="stock-legend">

                <span>
                  🟢 Normal: {materiaisDisponiveis.length}
                </span>

                <span>
                  🔴 Crítico: {materiaisCriticos.length}
                </span>

              </div>
            </>
          )}

        </article>

      </section>

      <section className="ai-banner">

        <div className="ai-icon">
          <Sparkles size={32} />
        </div>

        <div>
          <h2>Conheça o Summit AI</h2>

          <p>
            Inteligência artificial para auxiliar
            nas decisões do seu Studio.
          </p>
        </div>

        <Link
          to="/summit-ai"
          className="ai-button"
        >
          Explorar assistente
          <ArrowUpRight size={18} />
        </Link>

      </section>

    </div>
  )
}

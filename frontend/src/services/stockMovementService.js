
import api from './api'

export async function listarMovimentacoes() {
  const response = await api.get('/stock-movements')
  return response.data
}

export async function listarMovimentacoesPorMaterial(materialId) {
  const response = await api.get(
    `/stock-movements/material/${materialId}`
  )

  return response.data
}

export async function registrarMovimentacao(dados) {
  const response = await api.post('/stock-movements', dados)
  return response.data
}

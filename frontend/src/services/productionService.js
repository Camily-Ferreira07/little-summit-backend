
import api from './api'

export async function listarProducoes() {
  const response = await api.get('/production')
  return response.data
}

export async function simularProducao(productId, quantity) {
  const response = await api.post('/production/simulate', {
    productId,
    quantity
  })

  return response.data
}

export async function executarProducao(productId, quantity) {
  const response = await api.post('/production', {
    productId,
    quantity
  })

  return response.data
}

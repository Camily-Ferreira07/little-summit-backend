import api from './api'

export async function listarHistorico() {
  const response = await api.get('/history')
  return response.data
}
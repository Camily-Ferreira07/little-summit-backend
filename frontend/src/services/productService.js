
import api from './api'

export async function listarProdutos() {
    const response = await api.get('/products')
    return response.data
}

export async function listarProdutosAtivos() {
    const response = await api.get('/products/active')
    return response.data
}

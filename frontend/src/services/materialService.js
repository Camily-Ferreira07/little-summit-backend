
import api from './api'

export async function listarMateriais() {
    const response = await api.get('/materials')
    return response.data
}

export async function listarEstoqueCritico() {
    const response = await api.get('/materials/low-stock')
    return response.data
}

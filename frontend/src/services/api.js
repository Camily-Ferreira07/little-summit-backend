
import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

export function setCredentials(username, password) {
  api.defaults.auth = {
    username,
    password
  }
}

export function clearCredentials() {
  delete api.defaults.auth
}

export default api

import { apiRequest } from '../../../shared/api/apiClient'

export const authApi = {
  login: (dados) =>
    apiRequest('/auth/login', {
      method: 'POST',
      body: JSON.stringify(dados),
    }),

  cadastro: (dados) =>
    apiRequest('/auth/cadastro', {
      method: 'POST',
      body: JSON.stringify(dados),
    }),

  logout: () =>
    apiRequest('/auth/logout', {
      method: 'POST',
    }),

  me: () => apiRequest('/auth/me'),

  buscarUsuarios: (termo) =>
    apiRequest(`/usuarios/buscar?termo=${encodeURIComponent(termo)}`),
}
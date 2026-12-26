import { apiRequest } from '../../../shared/api/apiClient'

export const conviteApi = {
  criar: ({ telefoneDestino, emailDestino, metaId = null }) =>
    apiRequest('/convites', {
      method: 'POST',
      body: JSON.stringify({
        telefoneDestino: telefoneDestino || null,
        emailDestino: emailDestino || null,
        metaId,
      }),
    }),

  listarEnviados: () => apiRequest('/convites/enviados'),

  listarRecebidos: () => apiRequest('/convites/recebidos'),

  buscarPorToken: (token) => apiRequest(`/convites/${encodeURIComponent(token)}`),

  aceitar: (token) =>
    apiRequest(`/convites/${encodeURIComponent(token)}/aceitar`, {
      method: 'POST',
    }),

  recusar: (token) =>
    apiRequest(`/convites/${encodeURIComponent(token)}/recusar`, {
      method: 'POST',
    }),
}
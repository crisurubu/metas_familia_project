import { apiRequest } from '../../../shared/api/apiClient'

export const parceiroApi = {
  listarAceitos: () => apiRequest('/parceiros'),

  listarPendentes: () => apiRequest('/parceiros/pendentes'),

  solicitar: (destinatarioId) =>
    apiRequest('/parceiros/solicitar', {
      method: 'POST',
      body: JSON.stringify({ destinatarioId }),
    }),

  aceitar: (parceriaId) =>
    apiRequest(`/parceiros/${parceriaId}/aceitar`, {
      method: 'POST',
    }),

  recusar: (parceriaId) =>
    apiRequest(`/parceiros/${parceriaId}/recusar`, {
      method: 'POST',
    }),
}
import { apiRequest } from '../../../shared/api/apiClient'

export const metaApi = {
  listar: () => apiRequest('/metas'),

  buscarPorId: (metaId) => apiRequest(`/metas/${metaId}`),

  criar: (dados) =>
    apiRequest('/metas', {
      method: 'POST',
      body: JSON.stringify(dados),
    }),

  confirmarLinha: (metaId, numero) =>
    apiRequest(`/metas/${metaId}/linhas/${numero}/confirmar`, {
      method: 'PATCH',
    }),

  desfazerLinha: (metaId, numero) =>
    apiRequest(`/metas/${metaId}/linhas/${numero}/desfazer`, {
      method: 'PATCH',
    }),

  cancelar: (metaId) =>
    apiRequest(`/metas/${metaId}`, {
      method: 'DELETE',
    }),
}
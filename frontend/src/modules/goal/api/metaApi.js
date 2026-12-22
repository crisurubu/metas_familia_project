import { apiRequest } from '../../../shared/api/apiClient'

export const metaApi = {
  listar: () => apiRequest('/metas'),

  buscarPorId: (metaId) => apiRequest(`/metas/${metaId}`),

  criar: (dados) =>
    apiRequest('/metas', {
      method: 'POST',
      body: JSON.stringify(dados),
    }),

  adicionarParticipante: (metaId, identificador) =>
    apiRequest(`/metas/${metaId}/participantes`, {
      method: 'POST',
      body: JSON.stringify({ identificador }),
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
import { notificarGlobal } from '../context/ToastContext'

const BASE_URL = import.meta.env.VITE_API_URL || '/api'

function extrairMensagemErro(data) {
  if (data?.campos && typeof data.campos === 'object') {
    const detalhes = Object.values(data.campos).filter(Boolean)
    if (detalhes.length > 0) {
      return detalhes.join(' ')
    }
  }
  return data?.mensagem || data?.message || data?.erro || 'Erro ao processar requisição.'
}

export async function apiRequest(path, options = {}) {
  const { silenciarToast = false, ...fetchOptions } = options

  let response
  try {
    response = await fetch(`${BASE_URL}${path}`, {
      ...fetchOptions,
      credentials: 'include',
      headers: {
        'Content-Type': 'application/json',
        ...(fetchOptions.headers || {}),
      },
    })
  } catch {
    const mensagemRede = 'Sem conexão com o servidor. Verifique sua internet e tente novamente.'
    if (!silenciarToast) {
      notificarGlobal('erro', mensagemRede, 'Falha de conexão')
    }
    throw new Error(mensagemRede)
  }

  if (response.status === 204) {
    return null
  }

  const data = await response.json().catch(() => null)

  if (!response.ok) {
    const message = extrairMensagemErro(data)
    if (!silenciarToast) {
      if (response.status === 409) {
        notificarGlobal('aviso', message, 'Conflito')
      } else {
        notificarGlobal('erro', message)
      }
    }
    const erro = new Error(message)
    erro.status = response.status
    erro.data = data
    throw erro
  }

  return data
}
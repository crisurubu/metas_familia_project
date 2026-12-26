import { useEffect, useState } from 'react'
import { useToast } from '../../../shared/context/ToastContext'
import { conviteApi } from '../api/conviteApi'

function formatarMoeda(valor) {
  if (valor == null) return null
  return new Intl.NumberFormat('pt-BR', {
    style: 'currency',
    currency: 'BRL',
  }).format(valor)
}

export function ConvitePage({ token, usuario, onIrParaAuth, onFinalizar }) {
  const toast = useToast()

  const [convite, setConvite] = useState(null)
  const [carregando, setCarregando] = useState(true)
  const [processando, setProcessando] = useState(false)
  const [erro, setErro] = useState('')
  const [sucesso, setSucesso] = useState('')

  useEffect(() => {
    async function carregarConvite() {
      setCarregando(true)
      setErro('')
      try {
        const data = await conviteApi.buscarPorToken(token)
        setConvite(data)
      } catch (err) {
        setErro(err.message || 'Convite inválido ou não encontrado.')
      } finally {
        setCarregando(false)
      }
    }

    if (token) {
      carregarConvite()
    }
  }, [token])

  async function handleAceitar() {
    if (!usuario) {
      sessionStorage.setItem('convite_token_pendente', token)
      onIrParaAuth()
      return
    }

    setProcessando(true)
    setErro('')
    try {
      await conviteApi.aceitar(token)
      sessionStorage.removeItem('convite_token_pendente')
      const msg = 'Convite aceito! Vocês agora são parceiros no Metas Família.'
      setSucesso(msg)
      toast.sucesso(msg)
      setTimeout(() => {
        onFinalizar(convite?.metaId || null)
      }, 1500)
    } catch (err) {
      setErro(err.message || 'Não foi possível aceitar o convite.')
    } finally {
      setProcessando(false)
    }
  }

  async function handleRecusar() {
    if (!usuario) {
      sessionStorage.setItem('convite_token_pendente', token)
      onIrParaAuth()
      return
    }

    setProcessando(true)
    setErro('')
    try {
      await conviteApi.recusar(token)
      sessionStorage.removeItem('convite_token_pendente')
      const msg = 'Convite recusado.'
      setSucesso(msg)
      toast.aviso(msg)
      setTimeout(() => {
        onFinalizar(null)
      }, 1200)
    } catch (err) {
      setErro(err.message || 'Não foi possível recusar o convite.')
    } finally {
      setProcessando(false)
    }
  }

  return (
    <div style={styles.container}>
      <div style={styles.card}>
        <h1 style={styles.title}>Metas Família</h1>
        <p style={styles.subtitle}>Convite de parceria</p>

        {carregando ? (
          <p style={styles.text}>Carregando informações do convite...</p>
        ) : erro && !convite ? (
          <>
            <div style={styles.erro}>{erro}</div>
            <button type="button" onClick={() => onFinalizar(null)} style={styles.secondaryButton}>
              Ir para o início
            </button>
          </>
        ) : convite ? (
          <>
            <div style={styles.infoBox}>
              <p style={styles.infoText}>
                <strong>{convite.remetente?.nome || 'Um usuário'}</strong> (@
                {convite.remetente?.username || 'parceiro'}) convidou você para ser parceiro
                {convite.metaId ? ' e participar de uma meta em família!' : ' no Metas Família!'}
              </p>

              {convite.metaTitulo && (
                <div style={styles.metaBox}>
                  <p style={styles.metaLabel}>Meta vinculada</p>
                  <p style={styles.metaTitulo}>{convite.metaTitulo}</p>
                  {convite.metaValorAlvo != null && (
                    <p style={styles.metaValor}>
                      Valor alvo: {formatarMoeda(convite.metaValorAlvo)}
                    </p>
                  )}
                </div>
              )}

              <p style={styles.statusText}>Status: {convite.status}</p>
            </div>

            {erro && <div style={styles.erro}>{erro}</div>}
            {sucesso && <div style={styles.sucesso}>{sucesso}</div>}

            {convite.status === 'PENDENTE' && !sucesso && (
              <div style={styles.actions}>
                <button
                  type="button"
                  onClick={handleAceitar}
                  disabled={processando}
                  style={styles.primaryButton}
                >
                  {processando
                    ? 'Processando...'
                    : usuario
                    ? 'Aceitar convite'
                    : 'Entrar / Cadastrar para aceitar'}
                </button>

                {usuario && (
                  <button
                    type="button"
                    onClick={handleRecusar}
                    disabled={processando}
                    style={styles.dangerButton}
                  >
                    Recusar
                  </button>
                )}
              </div>
            )}

            {convite.status !== 'PENDENTE' && !sucesso && (
              <button type="button" onClick={() => onFinalizar(null)} style={styles.secondaryButton}>
                Voltar ao aplicativo
              </button>
            )}
          </>
        ) : null}
      </div>
    </div>
  )
}

const styles = {
  container: {
    minHeight: '100vh',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    backgroundColor: '#0f172a',
    padding: '1rem',
    fontFamily: 'system-ui, -apple-system, sans-serif',
  },
  card: {
    width: '100%',
    maxWidth: '440px',
    backgroundColor: '#1e293b',
    borderRadius: '12px',
    padding: '2rem',
    border: '1px solid #334155',
    boxShadow: '0 10px 25px rgba(0, 0, 0, 0.35)',
    textAlign: 'center',
  },
  title: {
    margin: 0,
    color: '#f8fafc',
    fontSize: '1.75rem',
  },
  subtitle: {
    margin: '0.35rem 0 1.5rem',
    color: '#94a3b8',
    fontSize: '0.9rem',
  },
  infoBox: {
    padding: '1rem',
    borderRadius: '8px',
    backgroundColor: '#0f172a',
    border: '1px solid #334155',
    marginBottom: '1.25rem',
  },
  infoText: {
    margin: 0,
    color: '#e2e8f0',
    fontSize: '0.95rem',
    lineHeight: 1.5,
  },
  metaBox: {
    marginTop: '0.9rem',
    padding: '0.75rem',
    borderRadius: '8px',
    backgroundColor: '#1e293b',
    border: '1px solid #334155',
    textAlign: 'left',
  },
  metaLabel: {
    margin: 0,
    color: '#94a3b8',
    fontSize: '0.75rem',
    textTransform: 'uppercase',
    letterSpacing: '0.04em',
  },
  metaTitulo: {
    margin: '0.2rem 0 0',
    color: '#f8fafc',
    fontSize: '0.95rem',
    fontWeight: 600,
  },
  metaValor: {
    margin: '0.25rem 0 0',
    color: '#10b981',
    fontSize: '0.88rem',
    fontWeight: 600,
  },
  statusText: {
    margin: '0.75rem 0 0',
    color: '#94a3b8',
    fontSize: '0.82rem',
  },
  text: {
    color: '#94a3b8',
    fontSize: '0.9rem',
  },
  actions: {
    display: 'flex',
    flexDirection: 'column',
    gap: '0.75rem',
  },
  primaryButton: {
    width: '100%',
    padding: '0.8rem',
    borderRadius: '8px',
    border: 'none',
    backgroundColor: '#10b981',
    color: '#0f172a',
    fontWeight: 700,
    fontSize: '0.95rem',
    cursor: 'pointer',
  },
  secondaryButton: {
    width: '100%',
    padding: '0.75rem',
    borderRadius: '8px',
    border: '1px solid #475569',
    backgroundColor: '#0f172a',
    color: '#e2e8f0',
    fontWeight: 600,
    cursor: 'pointer',
  },
  dangerButton: {
    width: '100%',
    padding: '0.7rem',
    borderRadius: '8px',
    border: '1px solid #ef4444',
    backgroundColor: 'rgba(239, 68, 68, 0.15)',
    color: '#fca5a5',
    fontWeight: 600,
    cursor: 'pointer',
  },
  erro: {
    padding: '0.7rem 0.85rem',
    borderRadius: '8px',
    backgroundColor: 'rgba(239, 68, 68, 0.15)',
    border: '1px solid #ef4444',
    color: '#fca5a5',
    fontSize: '0.85rem',
    marginBottom: '1rem',
  },
  sucesso: {
    padding: '0.7rem 0.85rem',
    borderRadius: '8px',
    backgroundColor: 'rgba(16, 185, 129, 0.15)',
    border: '1px solid #10b981',
    color: '#6ee7b7',
    fontSize: '0.85rem',
    marginBottom: '1rem',
  },
}
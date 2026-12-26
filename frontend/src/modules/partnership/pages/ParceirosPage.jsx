import { useEffect, useState } from 'react'
import { useToast } from '../../../shared/context/ToastContext'
import { authApi } from '../../identity/api/authApi'
import { parceiroApi } from '../api/parceiroApi'
import { conviteApi } from '../api/conviteApi'

const baseUrl = (import.meta.env.VITE_PUBLIC_URL || window.location.origin).replace(/\/$/, '')

function formatarMoeda(valor) {
  if (valor == null) return null
  return new Intl.NumberFormat('pt-BR', {
    style: 'currency',
    currency: 'BRL',
  }).format(valor)
}

export function ParceirosPage({ onVoltar }) {
  const toast = useToast()

  const [parceiros, setParceiros] = useState([])
  const [pendentes, setPendentes] = useState([])
  const [convitesRecebidos, setConvitesRecebidos] = useState([])
  const [convitesEnviados, setConvitesEnviados] = useState([])

  const [termoBusca, setTermoBusca] = useState('')
  const [resultadosBusca, setResultadosBusca] = useState([])
  const [buscando, setBuscando] = useState(false)

  const [telefoneConvite, setTelefoneConvite] = useState('')
  const [emailConvite, setEmailConvite] = useState('')
  const [ultimoLink, setUltimoLink] = useState('')

  const [carregando, setCarregando] = useState(true)
  const [processandoToken, setProcessandoToken] = useState(null)
  const [erro, setErro] = useState('')

  async function carregarDados() {
    setCarregando(true)
    setErro('')
    try {
      const [aceitosData, pendentesData, recebidosData, enviadosData] = await Promise.all([
        parceiroApi.listarAceitos(),
        parceiroApi.listarPendentes(),
        conviteApi.listarRecebidos(),
        conviteApi.listarEnviados(),
      ])
      setParceiros(aceitosData || [])
      setPendentes(pendentesData || [])
      setConvitesRecebidos(recebidosData || [])
      setConvitesEnviados(enviadosData || [])
    } catch (err) {
      setErro(err.message || 'Erro ao carregar parceiros e convites.')
    } finally {
      setCarregando(false)
    }
  }

  useEffect(() => {
    carregarDados()
  }, [])

  async function handleBuscarUsuarios(event) {
    event.preventDefault()
    if (!termoBusca.trim()) return

    setBuscando(true)
    setErro('')
    try {
      const data = await authApi.buscarUsuarios(termoBusca.trim())
      setResultadosBusca(data || [])
      if (!data || data.length === 0) {
        toast.aviso('Nenhum usuário encontrado com esse termo.')
      }
    } catch (err) {
      setErro(err.message || 'Erro ao buscar usuários.')
    } finally {
      setBuscando(false)
    }
  }

  async function handleSolicitarParceria(usuarioId) {
    setErro('')
    try {
      await parceiroApi.solicitar(usuarioId)
      toast.sucesso('Solicitação de parceria enviada com sucesso!')
      setResultadosBusca([])
      setTermoBusca('')
      await carregarDados()
    } catch (err) {
      setErro(err.message || 'Não foi possível enviar a solicitação.')
    }
  }

  async function handleResponderSolicitacao(parceriaId, aceitar) {
    setErro('')
    try {
      if (aceitar) {
        await parceiroApi.aceitar(parceriaId)
        toast.sucesso('Parceria aceita!')
      } else {
        await parceiroApi.recusar(parceriaId)
        toast.aviso('Solicitação recusada.')
      }
      await carregarDados()
    } catch (err) {
      setErro(err.message || 'Erro ao responder solicitação.')
    }
  }

  async function handleResponderConvite(token, aceitar) {
    setErro('')
    setProcessandoToken(token)
    try {
      if (aceitar) {
        await conviteApi.aceitar(token)
        toast.sucesso('Convite aceito! Parceria conectada.')
      } else {
        await conviteApi.recusar(token)
        toast.aviso('Convite recusado.')
      }
      await carregarDados()
    } catch (err) {
      setErro(err.message || 'Erro ao responder convite.')
    } finally {
      setProcessandoToken(null)
    }
  }

  async function handleCriarConviteWhatsapp(event) {
    event.preventDefault()
    setErro('')
    setUltimoLink('')

    if (!telefoneConvite.trim() && !emailConvite.trim()) {
      setErro('Informe o WhatsApp (telefone) ou o e-mail para gerar o convite.')
      return
    }

    try {
      const convite = await conviteApi.criar({
        telefoneDestino: telefoneConvite.trim(),
        emailDestino: emailConvite.trim(),
      })

      const link = `${baseUrl}/convite/${convite.token}`
      setUltimoLink(link)
      toast.sucesso('Convite gerado com sucesso!')
      setTelefoneConvite('')
      setEmailConvite('')
      await carregarDados()

      if (convite.telefoneDestino) {
        const mensagem = encodeURIComponent(
          `Olá! Quero te convidar para ser meu parceiro no Metas Família e acompanharmos nossas metas juntos. Acesse o link: ${link}`
        )
        const numeroLimpo = convite.telefoneDestino.replace(/\D/g, '')
        window.open(`https://wa.me/${numeroLimpo}?text=${mensagem}`, '_blank')
      }
    } catch (err) {
      setErro(err.message || 'Erro ao gerar convite.')
    }
  }

  async function handleCopiarLink(link) {
    try {
      await navigator.clipboard.writeText(link)
      toast.sucesso('Link copiado para a área de transferência!')
    } catch {
      toast.erro('Não foi possível copiar o link automaticamente.')
    }
  }

  return (
    <div style={styles.container}>
      <div style={styles.wrapper}>
        <div style={styles.topBar}>
          <div>
            <h1 style={styles.title}>Parceiros</h1>
            <p style={styles.subtitle}>
              Conecte familiares e amigos para compartilhar metas com 1 clique
            </p>
          </div>
          {onVoltar && (
            <button type="button" onClick={onVoltar} style={styles.secondaryButton}>
              ← Voltar
            </button>
          )}
        </div>

        {erro && <div style={styles.erro}>{erro}</div>}

        {/* Bloco 1: Buscar usuário que já tem conta */}
        <section style={styles.card}>
          <h2 style={styles.cardTitle}>Adicionar quem já tem conta</h2>
          <form onSubmit={handleBuscarUsuarios} style={styles.inlineForm}>
            <input
              type="text"
              value={termoBusca}
              onChange={(e) => setTermoBusca(e.target.value)}
              placeholder="Nome, username, e-mail ou telefone"
              style={{ ...styles.input, flex: 1 }}
            />
            <button type="submit" disabled={buscando} style={styles.primaryButton}>
              {buscando ? 'Buscando...' : 'Buscar'}
            </button>
          </form>

          {resultadosBusca.length > 0 && (
            <div style={styles.list}>
              {resultadosBusca.map((user) => (
                <div key={user.id} style={styles.listItem}>
                  <div>
                    <div style={styles.itemTitle}>{user.nome}</div>
                    <div style={styles.itemSub}>
                      @{user.username} • {user.email}
                    </div>
                  </div>
                  <button
                    type="button"
                    onClick={() => handleSolicitarParceria(user.id)}
                    style={styles.primaryButtonSmall}
                  >
                    + Solicitar
                  </button>
                </div>
              ))}
            </div>
          )}
        </section>

        {/* Bloco 2: Convidar via WhatsApp */}
        <section style={styles.card}>
          <h2 style={styles.cardTitle}>Convidar via WhatsApp</h2>
          <form onSubmit={handleCriarConviteWhatsapp} style={styles.gridForm}>
            <input
              type="tel"
              value={telefoneConvite}
              onChange={(e) => setTelefoneConvite(e.target.value)}
              placeholder="WhatsApp (ex: 15999999999)"
              style={styles.input}
            />
            <input
              type="email"
              value={emailConvite}
              onChange={(e) => setEmailConvite(e.target.value)}
              placeholder="Ou e-mail (opcional)"
              style={styles.input}
            />
            <button type="submit" style={styles.whatsappButton}>
              Gerar e abrir WhatsApp
            </button>
          </form>

          {ultimoLink && (
            <div style={styles.linkBox}>
              <span style={styles.linkText}>{ultimoLink}</span>
              <button
                type="button"
                onClick={() => handleCopiarLink(ultimoLink)}
                style={styles.secondaryButtonSmall}
              >
                Copiar link
              </button>
            </div>
          )}
        </section>

        {/* Bloco 3: Convites Recebidos */}
        {convitesRecebidos.length > 0 && (
          <section style={styles.card}>
            <h2 style={styles.cardTitle}>
              Convites recebidos ({convitesRecebidos.length})
            </h2>
            <div style={styles.list}>
              {convitesRecebidos.map((convite) => {
                const emProcessamento = processandoToken === convite.token
                return (
                  <div key={convite.id} style={styles.listItem}>
                    <div>
                      <div style={styles.itemTitle}>
                        {convite.remetente?.nome || 'Um usuário'}{' '}
                        {convite.remetente?.username
                          ? `(@${convite.remetente.username})`
                          : ''}
                      </div>
                      <div style={styles.itemSub}>
                        Convidou você para ser parceiro
                        {convite.metaTitulo ? ' em uma meta' : ' no Metas Família'}
                      </div>
                      {convite.metaTitulo && (
                        <div style={styles.metaBadge}>
                          Meta: <strong>{convite.metaTitulo}</strong>
                          {convite.metaValorAlvo != null
                            ? ` • Alvo: ${formatarMoeda(convite.metaValorAlvo)}`
                            : ''}
                        </div>
                      )}
                    </div>
                    <div style={styles.actions}>
                      <button
                        type="button"
                        disabled={emProcessamento}
                        onClick={() => handleResponderConvite(convite.token, true)}
                        style={styles.primaryButtonSmall}
                      >
                        {emProcessamento ? 'Aguarde...' : 'Aceitar'}
                      </button>
                      <button
                        type="button"
                        disabled={emProcessamento}
                        onClick={() => handleResponderConvite(convite.token, false)}
                        style={styles.dangerButtonSmall}
                      >
                        Recusar
                      </button>
                    </div>
                  </div>
                )
              })}
            </div>
          </section>
        )}

        {/* Bloco 4: Solicitações Pendentes Recebidas */}
        <section style={styles.card}>
          <h2 style={styles.cardTitle}>
            Solicitações pendentes ({pendentes.length})
          </h2>
          {carregando ? (
            <p style={styles.emptyText}>Carregando...</p>
          ) : pendentes.length === 0 ? (
            <p style={styles.emptyText}>Nenhuma solicitação pendente.</p>
          ) : (
            <div style={styles.list}>
              {pendentes.map((item) => (
                <div key={item.id} style={styles.listItem}>
                  <div>
                    <div style={styles.itemTitle}>
                      {item.parceiro?.nome || 'Usuário'}
                    </div>
                    <div style={styles.itemSub}>
                      @{item.parceiro?.username} • {item.parceiro?.email}
                    </div>
                  </div>
                  <div style={styles.actions}>
                    <button
                      type="button"
                      onClick={() => handleResponderSolicitacao(item.id, true)}
                      style={styles.primaryButtonSmall}
                    >
                      Aceitar
                    </button>
                    <button
                      type="button"
                      onClick={() => handleResponderSolicitacao(item.id, false)}
                      style={styles.dangerButtonSmall}
                    >
                      Recusar
                    </button>
                  </div>
                </div>
              ))}
            </div>
          )}
        </section>

        {/* Bloco 5: Meus Parceiros Aceitos */}
        <section style={styles.card}>
          <h2 style={styles.cardTitle}>
            Meus parceiros ({parceiros.length})
          </h2>
          {carregando ? (
            <p style={styles.emptyText}>Carregando...</p>
          ) : parceiros.length === 0 ? (
            <p style={styles.emptyText}>Você ainda não tem parceiros conectados.</p>
          ) : (
            <div style={styles.list}>
              {parceiros.map((item) => (
                <div key={item.id} style={styles.listItem}>
                  <div>
                    <div style={styles.itemTitle}>
                      {item.parceiro?.nome || 'Usuário'}
                    </div>
                    <div style={styles.itemSub}>
                      @{item.parceiro?.username} • {item.parceiro?.email}
                    </div>
                  </div>
                  <span style={styles.badgeAceita}>Parceiro</span>
                </div>
              ))}
            </div>
          )}
        </section>

        {/* Bloco 6: Convites Enviados */}
        {convitesEnviados.length > 0 && (
          <section style={styles.card}>
            <h2 style={styles.cardTitle}>
              Convites enviados ({convitesEnviados.length})
            </h2>
            <div style={styles.list}>
              {convitesEnviados.map((convite) => {
                const link = `${baseUrl}/convite/${convite.token}`
                return (
                  <div key={convite.id} style={styles.listItem}>
                    <div>
                      <div style={styles.itemTitle}>
                        {convite.telefoneDestino || convite.emailDestino}
                      </div>
                      <div style={styles.itemSub}>Status: {convite.status}</div>
                      {convite.metaTitulo && (
                        <div style={styles.metaBadge}>
                          Meta: <strong>{convite.metaTitulo}</strong>
                          {convite.metaValorAlvo != null
                            ? ` • Alvo: ${formatarMoeda(convite.metaValorAlvo)}`
                            : ''}
                        </div>
                      )}
                    </div>
                    {convite.status === 'PENDENTE' && (
                      <button
                        type="button"
                        onClick={() => handleCopiarLink(link)}
                        style={styles.secondaryButtonSmall}
                      >
                        Copiar link
                      </button>
                    )}
                  </div>
                )
              })}
            </div>
          </section>
        )}
      </div>
    </div>
  )
}

const styles = {
  container: {
    minHeight: '100vh',
    backgroundColor: '#0f172a',
    color: '#f8fafc',
    padding: '1.5rem 1rem',
    fontFamily: 'system-ui, -apple-system, sans-serif',
  },
  wrapper: {
    maxWidth: '820px',
    margin: '0 auto',
    display: 'flex',
    flexDirection: 'column',
    gap: '1.25rem',
  },
  topBar: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
    gap: '1rem',
    flexWrap: 'wrap',
  },
  title: {
    margin: 0,
    fontSize: '1.75rem',
    color: '#f8fafc',
  },
  subtitle: {
    margin: '0.35rem 0 0',
    color: '#94a3b8',
    fontSize: '0.9rem',
  },
  card: {
    backgroundColor: '#1e293b',
    borderRadius: '12px',
    padding: '1.25rem',
    border: '1px solid #334155',
  },
  cardTitle: {
    margin: '0 0 1rem',
    fontSize: '1.05rem',
    color: '#f8fafc',
  },
  inlineForm: {
    display: 'flex',
    gap: '0.75rem',
    flexWrap: 'wrap',
  },
  gridForm: {
    display: 'grid',
    gridTemplateColumns: 'repeat(auto-fit, minmax(180px, 1fr))',
    gap: '0.75rem',
  },
  input: {
    padding: '0.7rem 0.85rem',
    borderRadius: '8px',
    border: '1px solid #475569',
    backgroundColor: '#0f172a',
    color: '#f8fafc',
    fontSize: '0.92rem',
    outline: 'none',
  },
  primaryButton: {
    padding: '0.7rem 1.2rem',
    borderRadius: '8px',
    border: 'none',
    backgroundColor: '#10b981',
    color: '#0f172a',
    fontWeight: 700,
    cursor: 'pointer',
  },
  primaryButtonSmall: {
    padding: '0.45rem 0.85rem',
    borderRadius: '6px',
    border: 'none',
    backgroundColor: '#10b981',
    color: '#0f172a',
    fontWeight: 700,
    fontSize: '0.85rem',
    cursor: 'pointer',
  },
  whatsappButton: {
    padding: '0.7rem 1rem',
    borderRadius: '8px',
    border: 'none',
    backgroundColor: '#22c55e',
    color: '#052e16',
    fontWeight: 700,
    cursor: 'pointer',
  },
  secondaryButton: {
    padding: '0.6rem 1rem',
    borderRadius: '8px',
    border: '1px solid #475569',
    backgroundColor: '#0f172a',
    color: '#e2e8f0',
    fontWeight: 600,
    cursor: 'pointer',
  },
  secondaryButtonSmall: {
    padding: '0.45rem 0.8rem',
    borderRadius: '6px',
    border: '1px solid #475569',
    backgroundColor: '#0f172a',
    color: '#e2e8f0',
    fontWeight: 600,
    fontSize: '0.82rem',
    cursor: 'pointer',
  },
  dangerButtonSmall: {
    padding: '0.45rem 0.85rem',
    borderRadius: '6px',
    border: '1px solid #ef4444',
    backgroundColor: 'rgba(239, 68, 68, 0.15)',
    color: '#fca5a5',
    fontWeight: 600,
    fontSize: '0.85rem',
    cursor: 'pointer',
  },
  list: {
    display: 'flex',
    flexDirection: 'column',
    gap: '0.65rem',
    marginTop: '0.85rem',
  },
  listItem: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
    gap: '0.75rem',
    padding: '0.75rem',
    borderRadius: '8px',
    backgroundColor: '#0f172a',
    border: '1px solid #334155',
    flexWrap: 'wrap',
  },
  itemTitle: {
    fontWeight: 600,
    color: '#f8fafc',
    fontSize: '0.95rem',
  },
  itemSub: {
    color: '#94a3b8',
    fontSize: '0.82rem',
    marginTop: '0.15rem',
  },
  metaBadge: {
    marginTop: '0.35rem',
    display: 'inline-block',
    padding: '0.2rem 0.55rem',
    borderRadius: '6px',
    backgroundColor: 'rgba(16, 185, 129, 0.12)',
    border: '1px solid rgba(16, 185, 129, 0.35)',
    color: '#6ee7b7',
    fontSize: '0.78rem',
  },
  actions: {
    display: 'flex',
    gap: '0.5rem',
  },
  badgeAceita: {
    padding: '0.3rem 0.65rem',
    borderRadius: '999px',
    backgroundColor: 'rgba(16, 185, 129, 0.15)',
    border: '1px solid #10b981',
    color: '#6ee7b7',
    fontSize: '0.78rem',
    fontWeight: 600,
  },
  linkBox: {
    marginTop: '0.85rem',
    padding: '0.7rem 0.85rem',
    borderRadius: '8px',
    backgroundColor: '#0f172a',
    border: '1px solid #475569',
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
    gap: '0.75rem',
    flexWrap: 'wrap',
  },
  linkText: {
    color: '#6ee7b7',
    fontSize: '0.82rem',
    wordBreak: 'break-all',
  },
  emptyText: {
    margin: 0,
    color: '#94a3b8',
    fontSize: '0.9rem',
  },
  erro: {
    padding: '0.7rem 0.85rem',
    borderRadius: '8px',
    backgroundColor: 'rgba(239, 68, 68, 0.15)',
    border: '1px solid #ef4444',
    color: '#fca5a5',
    fontSize: '0.85rem',
  },
}
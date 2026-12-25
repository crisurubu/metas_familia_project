import { useCallback, useEffect, useState } from 'react'
import { Client } from '@stomp/stompjs'
import { useToast } from '../../../shared/context/ToastContext'
import { metaApi } from '../api/metaApi'
import { TabelaProgressiva } from '../components/TabelaProgressiva'
import { parceiroApi } from '../../partnership/api/parceiroApi'
import { conviteApi } from '../../partnership/api/conviteApi'
import { formatarMoeda, formatarPercentual } from '../../../shared/utils/formatadores'

function obterWsUrl() {
  const apiBase = import.meta.env.VITE_API_URL || window.location.origin
  const baseLimpa = apiBase.replace(/\/api\/?$/, '').replace(/\/+$/, '')
  return baseLimpa.replace(/^http/, 'ws') + '/ws'
}

export function MetaDetalhePage({ metaId, onVoltar }) {
  const toast = useToast()

  const [meta, setMeta] = useState(null)
  const [carregando, setCarregando] = useState(true)
  const [erro, setErro] = useState('')
  const [processandoNumero, setProcessandoNumero] = useState(null)
  const [cancelando, setCancelando] = useState(false)

  // Estados para adicionar participante
  const [identificador, setIdentificador] = useState('')
  const [adicionando, setAdicionando] = useState(false)
  const [erroParticipante, setErroParticipante] = useState('')

  // Estados para parceiros aceitos e convite via WhatsApp
  const [parceiros, setParceiros] = useState([])
  const [adicionandoParceiroId, setAdicionandoParceiroId] = useState(null)
  const [telefoneConvite, setTelefoneConvite] = useState('')
  const [gerandoConvite, setGerandoConvite] = useState(false)
  const [ultimoLinkConvite, setUltimoLinkConvite] = useState('')

  const carregarMeta = useCallback(async () => {
    setCarregando(true)
    setErro('')
    try {
      const [dataMeta, dataParceiros] = await Promise.all([
        metaApi.buscarPorId(metaId),
        parceiroApi.listarAceitos().catch(() => []),
      ])
      setMeta(dataMeta)
      setParceiros(Array.isArray(dataParceiros) ? dataParceiros : [])
    } catch (err) {
      setErro(err.message || 'Erro ao carregar detalhes da meta.')
    } finally {
      setCarregando(false)
    }
  }, [metaId])

  useEffect(() => {
    carregarMeta()
  }, [carregarMeta])

  // WebSocket STOMP para atualizar a meta em tempo real
  useEffect(() => {
    if (!metaId) return

    const client = new Client({
      brokerURL: obterWsUrl(),
      reconnectDelay: 5000,
      onConnect: () => {
        client.subscribe(`/topic/metas/${metaId}`, (mensagem) => {
          try {
            const atualizada = JSON.parse(mensagem.body)
            setMeta(atualizada)
          } catch {
            // ignora payload inválido
          }
        })
      },
    })

    client.activate()

    return () => {
      client.deactivate()
    }
  }, [metaId])

  async function handleAlternarLinha(linha) {
    setErro('')
    setProcessandoNumero(linha.numero)
    try {
      const atualizada = linha.confirmada
        ? await metaApi.desfazerLinha(metaId, linha.numero)
        : await metaApi.confirmarLinha(metaId, linha.numero)
      setMeta(atualizada)

      if (linha.confirmada) {
        toast.aviso(`Confirmação da linha #${linha.numero} desfeita.`)
      } else {
        toast.sucesso(`Depósito da linha #${linha.numero} confirmado!`)
      }
    } catch (err) {
      setErro(err.message || 'Erro ao atualizar depósito.')
    } finally {
      setProcessandoNumero(null)
    }
  }

  async function handleAdicionarParticipante(event) {
    event.preventDefault()
    setErroParticipante('')

    if (!identificador.trim()) {
      setErroParticipante('Informe o username ou e-mail do familiar.')
      return
    }

    setAdicionando(true)
    try {
      const atualizada = await metaApi.adicionarParticipante(metaId, identificador.trim())
      setMeta(atualizada)
      setIdentificador('')
      toast.sucesso('Participante adicionado com sucesso!')
    } catch (err) {
      setErroParticipante(err.message || 'Erro ao adicionar participante.')
    } finally {
      setAdicionando(false)
    }
  }

  async function handleAdicionarParceiroRapido(parceiro) {
    setErroParticipante('')

    const idOuIdentificador = parceiro.username || parceiro.email
    if (!idOuIdentificador) {
      setErroParticipante('Não foi possível identificar este parceiro.')
      return
    }

    setAdicionandoParceiroId(parceiro.id)
    try {
      const atualizada = await metaApi.adicionarParticipante(metaId, idOuIdentificador)
      setMeta(atualizada)
      toast.sucesso(`${parceiro.nome || parceiro.username} adicionado(a) à meta!`)
    } catch (err) {
      setErroParticipante(err.message || 'Erro ao adicionar parceiro na meta.')
    } finally {
      setAdicionandoParceiroId(null)
    }
  }

  async function handleConvidarWhatsapp(event) {
    event.preventDefault()
    setErroParticipante('')
    setUltimoLinkConvite('')

    if (!telefoneConvite.trim()) {
      setErroParticipante('Informe o número do WhatsApp para gerar o convite desta meta.')
      return
    }

    setGerandoConvite(true)
    try {
      const convite = await conviteApi.criar({
        telefoneDestino: telefoneConvite.trim(),
        metaId,
      })

      const link = `${window.location.origin}/convite/${convite.token}`
      setUltimoLinkConvite(link)
      setTelefoneConvite('')
      toast.sucesso('Convite para esta meta gerado com sucesso!')

      const mensagem = encodeURIComponent(
        `Olá! Te convidei para participar da meta "${meta.titulo}" no Metas Família. Acesse o link para aceitar: ${link}`
      )
      const numeroLimpo = (convite.telefoneDestino || telefoneConvite).replace(/\D/g, '')
      window.open(`https://wa.me/${numeroLimpo}?text=${mensagem}`, '_blank')
    } catch (err) {
      setErroParticipante(err.message || 'Erro ao gerar convite via WhatsApp.')
    } finally {
      setGerandoConvite(false)
    }
  }

  async function handleCopiarLink() {
    try {
      await navigator.clipboard.writeText(ultimoLinkConvite)
      toast.sucesso('Link do convite copiado!')
    } catch {
      toast.erro('Não foi possível copiar o link automaticamente.')
    }
  }

  async function handleCancelarMeta() {
    if (!window.confirm('Tem certeza que deseja cancelar esta meta?')) {
      return
    }
    setErro('')
    setCancelando(true)
    try {
      const atualizada = await metaApi.cancelar(metaId)
      setMeta(atualizada)
      toast.aviso('Meta cancelada.')
    } catch (err) {
      setErro(err.message || 'Erro ao cancelar meta.')
    } finally {
      setCancelando(false)
    }
  }

  if (carregando) {
    return (
      <div style={styles.page}>
        <div style={styles.container}>
          <p style={styles.estado}>Carregando meta...</p>
        </div>
      </div>
    )
  }

  if (!meta) {
    return (
      <div style={styles.page}>
        <div style={styles.container}>
          <button type="button" onClick={onVoltar} style={styles.backBtn}>
            ← Voltar
          </button>
          {erro && <div style={styles.erro}>{erro}</div>}
        </div>
      </div>
    )
  }

  const percentual = Math.min(100, Number(meta.percentualConcluido || 0))
  const participantes = meta.participantes || []

  // Filtra parceiros aceitos que ainda não estão na meta
  const idsNaMeta = new Set(
    participantes
      .flatMap((p) => [p.id, p.usuarioId, p.username, p.email])
      .filter(Boolean)
  )
  const parceirosDisponiveis = parceiros
    .map((item) => item.parceiro)
    .filter(
      (p) =>
        p &&
        !idsNaMeta.has(p.id) &&
        !idsNaMeta.has(p.username) &&
        !idsNaMeta.has(p.email)
    )

  return (
    <div style={styles.page}>
      <div style={styles.container}>
        <div style={styles.topBar}>
          <button type="button" onClick={onVoltar} style={styles.backBtn}>
            ← Voltar para metas
          </button>
          {meta.status !== 'CANCELADA' && (
            <button
              type="button"
              disabled={cancelando}
              onClick={handleCancelarMeta}
              style={styles.cancelBtn}
            >
              {cancelando ? 'Cancelando...' : 'Cancelar meta'}
            </button>
          )}
        </div>

        {erro && <div style={styles.erro}>{erro}</div>}

        <div style={styles.resumoCard}>
          <div style={styles.resumoHeader}>
            <div>
              <h1 style={styles.title}>{meta.titulo}</h1>
              <p style={styles.pix}>Chave PIX: {meta.chavePix}</p>
            </div>
            <span style={styles.badge}>{meta.status}</span>
          </div>

          <div style={styles.metricas}>
            <div>
              <span style={styles.metricaLabel}>Acumulado</span>
              <strong style={styles.metricaVerde}>
                {formatarMoeda(meta.valorAcumulado)}
              </strong>
            </div>
            <div>
              <span style={styles.metricaLabel}>Valor Alvo</span>
              <strong style={styles.metricaValor}>
                {formatarMoeda(meta.valorAlvo)}
              </strong>
            </div>
            <div>
              <span style={styles.metricaLabel}>Progresso</span>
              <strong style={styles.metricaValor}>
                {formatarPercentual(percentual)} ({meta.linhasConfirmadas}/{meta.totalLinhas})
              </strong>
            </div>
          </div>

          <div style={styles.progressTrack}>
            <div style={{ ...styles.progressFill, width: `${percentual}%` }} />
          </div>
        </div>

        <div style={styles.participantesCard}>
          <div style={styles.participantesHeader}>
            <h2 style={styles.participantesTitle}>
              Participantes ({participantes.length})
            </h2>
          </div>

          {participantes.length > 0 && (
            <div style={styles.participantesLista}>
              {participantes.map((p, index) => (
                <span key={p.id || p.usuarioId || index} style={styles.participanteBadge}>
                  {p.nome || p.username || p.email || p.usuarioId}
                </span>
              ))}
            </div>
          )}

          {meta.status !== 'CANCELADA' && (
            <>
              <form onSubmit={handleAdicionarParticipante} style={styles.participanteForm}>
                <input
                  type="text"
                  value={identificador}
                  onChange={(e) => setIdentificador(e.target.value)}
                  placeholder="Username ou e-mail do familiar"
                  disabled={adicionando}
                  style={styles.input}
                />
                <button
                  type="submit"
                  disabled={adicionando}
                  style={styles.addBtn}
                >
                  {adicionando ? 'Adicionando...' : '+ Adicionar'}
                </button>
              </form>

              {/* Parceiros aceitos com adição em 1 clique */}
              {parceirosDisponiveis.length > 0 && (
                <div style={styles.subSection}>
                  <span style={styles.subLabel}>Adicionar parceiro com 1 clique:</span>
                  <div style={styles.parceirosChips}>
                    {parceirosDisponiveis.map((parceiro) => (
                      <button
                        key={parceiro.id}
                        type="button"
                        disabled={adicionandoParceiroId === parceiro.id}
                        onClick={() => handleAdicionarParceiroRapido(parceiro)}
                        style={styles.parceiroChipBtn}
                      >
                        {adicionandoParceiroId === parceiro.id
                          ? 'Adicionando...'
                          : `+ ${parceiro.nome || parceiro.username}`}
                      </button>
                    ))}
                  </div>
                </div>
              )}

              {/* Convidar via WhatsApp vinculado a esta meta */}
              <div style={styles.subSection}>
                <span style={styles.subLabel}>Convidar para esta meta via WhatsApp:</span>
                <form onSubmit={handleConvidarWhatsapp} style={styles.participanteForm}>
                  <input
                    type="tel"
                    value={telefoneConvite}
                    onChange={(e) => setTelefoneConvite(e.target.value)}
                    placeholder="WhatsApp (ex: 15999999999)"
                    disabled={gerandoConvite}
                    style={styles.input}
                  />
                  <button
                    type="submit"
                    disabled={gerandoConvite}
                    style={styles.whatsappBtn}
                  >
                    {gerandoConvite ? 'Gerando...' : 'Convidar via WhatsApp'}
                  </button>
                </form>

                {ultimoLinkConvite && (
                  <div style={styles.linkBox}>
                    <span style={styles.linkText}>{ultimoLinkConvite}</span>
                    <button
                      type="button"
                      onClick={handleCopiarLink}
                      style={styles.copyBtn}
                    >
                      Copiar link
                    </button>
                  </div>
                )}
              </div>
            </>
          )}

          {erroParticipante && <div style={styles.msgErro}>{erroParticipante}</div>}
        </div>

        <section style={styles.section}>
          <h2 style={styles.sectionTitle}>Tabela Progressiva</h2>
          <p style={styles.sectionHint}>
            Clique em uma célula para confirmar o depósito. Clique novamente se precisar desfazer.
          </p>
          <TabelaProgressiva
            linhas={meta.linhas || []}
            statusMeta={meta.status}
            processandoNumero={processandoNumero}
            onAlternarLinha={handleAlternarLinha}
            chavePix={meta.chavePix}
          />
        </section>
      </div>
    </div>
  )
}

const styles = {
  page: {
    minHeight: '100vh',
    backgroundColor: '#0f172a',
    color: '#f8fafc',
    fontFamily: 'system-ui, -apple-system, sans-serif',
    padding: '1.5rem 1.25rem 3rem',
  },
  container: {
    maxWidth: '1100px',
    margin: '0 auto',
  },
  topBar: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: '1.25rem',
    gap: '1rem',
    flexWrap: 'wrap',
  },
  backBtn: {
    padding: '0.55rem 0.95rem',
    borderRadius: '8px',
    border: '1px solid #334155',
    backgroundColor: '#1e293b',
    color: '#f8fafc',
    cursor: 'pointer',
    fontWeight: 600,
    fontSize: '0.9rem',
  },
  cancelBtn: {
    padding: '0.55rem 0.95rem',
    borderRadius: '8px',
    border: '1px solid rgba(239, 68, 68, 0.5)',
    backgroundColor: 'rgba(239, 68, 68, 0.12)',
    color: '#fca5a5',
    cursor: 'pointer',
    fontWeight: 600,
    fontSize: '0.85rem',
  },
  resumoCard: {
    backgroundColor: '#1e293b',
    border: '1px solid #334155',
    borderRadius: '12px',
    padding: '1.5rem',
    marginBottom: '1.25rem',
  },
  resumoHeader: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'flex-start',
    gap: '1rem',
    marginBottom: '1.25rem',
    flexWrap: 'wrap',
  },
  title: {
    margin: 0,
    fontSize: '1.5rem',
  },
  pix: {
    margin: '0.35rem 0 0',
    color: '#94a3b8',
    fontSize: '0.9rem',
  },
  badge: {
    fontSize: '0.75rem',
    fontWeight: 700,
    padding: '0.25rem 0.65rem',
    borderRadius: '999px',
    backgroundColor: 'rgba(16, 185, 129, 0.15)',
    color: '#6ee7b7',
    border: '1px solid rgba(16, 185, 129, 0.4)',
  },
  metricas: {
    display: 'grid',
    gridTemplateColumns: 'repeat(auto-fit, minmax(160px, 1fr))',
    gap: '1rem',
    marginBottom: '1.25rem',
  },
  metricaLabel: {
    display: 'block',
    color: '#94a3b8',
    fontSize: '0.78rem',
    marginBottom: '0.2rem',
  },
  metricaVerde: {
    color: '#10b981',
    fontSize: '1.3rem',
  },
  metricaValor: {
    color: '#f8fafc',
    fontSize: '1.15rem',
  },
  progressTrack: {
    width: '100%',
    height: '10px',
    backgroundColor: '#0f172a',
    borderRadius: '999px',
    overflow: 'hidden',
  },
  progressFill: {
    height: '100%',
    backgroundColor: '#10b981',
    borderRadius: '999px',
    transition: 'width 0.3s ease',
  },
  participantesCard: {
    backgroundColor: '#1e293b',
    border: '1px solid #334155',
    borderRadius: '12px',
    padding: '1.25rem 1.5rem',
    marginBottom: '2rem',
  },
  participantesHeader: {
    marginBottom: '0.75rem',
  },
  participantesTitle: {
    margin: 0,
    fontSize: '1rem',
    color: '#f8fafc',
  },
  participantesLista: {
    display: 'flex',
    flexWrap: 'wrap',
    gap: '0.5rem',
    marginBottom: '1rem',
  },
  participanteBadge: {
    padding: '0.3rem 0.7rem',
    borderRadius: '999px',
    backgroundColor: '#0f172a',
    border: '1px solid #334155',
    color: '#cbd5e1',
    fontSize: '0.82rem',
  },
  participanteForm: {
    display: 'flex',
    gap: '0.75rem',
    flexWrap: 'wrap',
  },
  subSection: {
    marginTop: '1rem',
    paddingTop: '1rem',
    borderTop: '1px solid #334155',
  },
  subLabel: {
    display: 'block',
    color: '#94a3b8',
    fontSize: '0.82rem',
    marginBottom: '0.55rem',
  },
  parceirosChips: {
    display: 'flex',
    flexWrap: 'wrap',
    gap: '0.5rem',
  },
  parceiroChipBtn: {
    padding: '0.45rem 0.8rem',
    borderRadius: '999px',
    border: '1px solid #10b981',
    backgroundColor: 'rgba(16, 185, 129, 0.12)',
    color: '#6ee7b7',
    fontSize: '0.84rem',
    fontWeight: 600,
    cursor: 'pointer',
  },
  input: {
    flex: '1 1 240px',
    padding: '0.65rem 0.85rem',
    borderRadius: '8px',
    border: '1px solid #475569',
    backgroundColor: '#0f172a',
    color: '#f8fafc',
    fontSize: '0.9rem',
    outline: 'none',
  },
  addBtn: {
    padding: '0.65rem 1.15rem',
    borderRadius: '8px',
    border: 'none',
    backgroundColor: '#10b981',
    color: '#0f172a',
    cursor: 'pointer',
    fontWeight: 700,
    fontSize: '0.9rem',
  },
  whatsappBtn: {
    padding: '0.65rem 1.15rem',
    borderRadius: '8px',
    border: 'none',
    backgroundColor: '#22c55e',
    color: '#052e16',
    cursor: 'pointer',
    fontWeight: 700,
    fontSize: '0.9rem',
  },
  linkBox: {
    marginTop: '0.75rem',
    padding: '0.6rem 0.85rem',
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
  copyBtn: {
    padding: '0.35rem 0.7rem',
    borderRadius: '6px',
    border: '1px solid #475569',
    backgroundColor: '#1e293b',
    color: '#e2e8f0',
    fontSize: '0.8rem',
    fontWeight: 600,
    cursor: 'pointer',
  },
  msgErro: {
    marginTop: '0.65rem',
    color: '#fca5a5',
    fontSize: '0.85rem',
  },
  section: {
    marginTop: '1rem',
  },
  sectionTitle: {
    margin: 0,
    fontSize: '1.2rem',
  },
  sectionHint: {
    margin: '0.3rem 0 1.25rem',
    color: '#94a3b8',
    fontSize: '0.88rem',
  },
  estado: {
    color: '#94a3b8',
    textAlign: 'center',
    marginTop: '3rem',
  },
  erro: {
    padding: '0.75rem 1rem',
    borderRadius: '8px',
    backgroundColor: 'rgba(239, 68, 68, 0.15)',
    border: '1px solid #ef4444',
    color: '#fca5a5',
    marginBottom: '1.25rem',
  },
}
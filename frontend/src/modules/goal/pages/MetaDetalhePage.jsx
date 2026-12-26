import { useCallback, useEffect, useRef, useState } from 'react'
import { Client } from '@stomp/stompjs'
import { useToast } from '../../../shared/context/ToastContext'
import { ModalConfirmacao } from '../../../shared/components/ModalConfirmacao'
import { metaApi } from '../api/metaApi'
import { TabelaProgressiva } from '../components/TabelaProgressiva'
import { parceiroApi } from '../../partnership/api/parceiroApi'
import { conviteApi } from '../../partnership/api/conviteApi'
import { formatarMoeda, formatarPercentual } from '../../../shared/utils/formatadores'

const MESES = [
  { valor: 1, label: 'Janeiro' },
  { valor: 2, label: 'Fevereiro' },
  { valor: 3, label: 'Março' },
  { valor: 4, label: 'Abril' },
  { valor: 5, label: 'Maio' },
  { valor: 6, label: 'Junho' },
  { valor: 7, label: 'Julho' },
  { valor: 8, label: 'Agosto' },
  { valor: 9, label: 'Setembro' },
  { valor: 10, label: 'Outubro' },
  { valor: 11, label: 'Novembro' },
  { valor: 12, label: 'Dezembro' },
]

const LABEL_FREQUENCIA = {
  MENSAL: 'Mensal',
  QUINZENAL: 'Quinzenal',
  SEMANAL: 'Semanal',
}

function obterWsUrl() {
  const apiBase = import.meta.env.VITE_API_URL || window.location.origin
  const baseLimpa = apiBase.replace(/\/api\/?$/, '').replace(/\/+$/, '')
  return baseLimpa.replace(/^http/, 'ws') + '/ws'
}

function formatarDataHora(isoString) {
  if (!isoString) return '-'
  try {
    return new Intl.DateTimeFormat('pt-BR', {
      day: '2-digit',
      month: '2-digit',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    }).format(new Date(isoString))
  } catch {
    return isoString
  }
}

function formatarDataCurta(isoDate) {
  if (!isoDate) return ''
  try {
    const [ano, mes, dia] = isoDate.split('-')
    return `${dia}/${mes}/${ano}`
  } catch {
    return isoDate
  }
}

export function MetaDetalhePage({ metaId, onVoltar }) {
  const toast = useToast()

  const hoje = new Date()
  const [anoExtrato, setAnoExtrato] = useState(hoje.getFullYear())
  const [mesExtrato, setMesExtrato] = useState(hoje.getMonth() + 1)

  const [meta, setMeta] = useState(null)
  const [carregando, setCarregando] = useState(true)
  const [erro, setErro] = useState('')
  const [processandoNumero, setProcessandoNumero] = useState(null)
  const [cancelando, setCancelando] = useState(false)
  const [confirmacao, setConfirmacao] = useState(null)
  const [desfazerDepositos, setDesfazerDepositos] = useState(false)
  const [comprovanteEstorno, setComprovanteEstorno] = useState(null)

  // Estados do extrato mensal
  const [extrato, setExtrato] = useState(null)
  const [carregandoExtrato, setCarregandoExtrato] = useState(false)
  const [erroExtrato, setErroExtrato] = useState('')

  // Estados para adicionar/remover participante
  const [identificador, setIdentificador] = useState('')
  const [adicionando, setAdicionando] = useState(false)
  const [removendoId, setRemovendoId] = useState(null)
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

  const carregarExtrato = useCallback(async () => {
    if (!metaId) return
    setCarregandoExtrato(true)
    setErroExtrato('')
    try {
      const data = await metaApi.consultarExtrato(metaId, anoExtrato, mesExtrato)
      setExtrato(data)
    } catch (err) {
      setErroExtrato(err.message || 'Erro ao carregar extrato mensal.')
    } finally {
      setCarregandoExtrato(false)
    }
  }, [metaId, anoExtrato, mesExtrato])

  const carregarExtratoRef = useRef(carregarExtrato)

  useEffect(() => {
    carregarExtratoRef.current = carregarExtrato
  }, [carregarExtrato])

  useEffect(() => {
    carregarMeta()
  }, [carregarMeta])

  useEffect(() => {
    carregarExtrato()
  }, [carregarExtrato])

  // WebSocket STOMP para atualizar a meta e o extrato mensal em tempo real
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
            carregarExtratoRef.current?.()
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
      await carregarExtrato()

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

  function handleRemoverParticipante(participante) {
    const participanteId = participante.usuarioId || participante.id
    if (!participanteId) return

    const nome = participante.nome || participante.username || participante.email || 'este participante'
    setDesfazerDepositos(false)
    setConfirmacao({
      tipo: 'removerParticipante',
      participante,
      titulo: 'Remover participante',
      mensagem: `Deseja remover ${nome} desta meta?`,
      textoConfirmar: 'Remover parceiro',
    })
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

  function handleCancelarMeta() {
    setConfirmacao({
      tipo: 'cancelarMeta',
      titulo: 'Cancelar meta',
      mensagem: 'Tem certeza que deseja cancelar esta meta? Essa ação encerrará novos depósitos.',
      textoConfirmar: 'Cancelar meta',
    })
  }

  async function executarConfirmacao() {
    if (!confirmacao) return

    if (confirmacao.tipo === 'removerParticipante') {
      const participante = confirmacao.participante
      const participanteId = participante.usuarioId || participante.id
      const nome = participante.nome || participante.username || participante.email || 'este participante'

      setErroParticipante('')
      setRemovendoId(participanteId)
      try {
        const resultado = await metaApi.removerParticipante(metaId, participanteId, desfazerDepositos)
        const metaAtualizada = resultado.meta || resultado
        setMeta(metaAtualizada)
        setConfirmacao(null)
        setDesfazerDepositos(false)

        if (resultado.depositosEstornados) {
          await carregarExtrato()
          setComprovanteEstorno({
            metaTitulo: metaAtualizada.titulo,
            chavePix: metaAtualizada.chavePix,
            donoNome: metaAtualizada.donoNome,
            participanteNome: resultado.participanteRemovidoNome || nome,
            estornadoEm: resultado.estornadoEm,
            totalEstornado: resultado.totalEstornado,
            quantidadeEstornos: resultado.quantidadeEstornos,
            itensEstornados: resultado.itensEstornados || [],
          })
          toast.aviso(`${nome} removido(a) e depósitos estornados com sucesso!`)
        } else if (desfazerDepositos) {
          toast.aviso(`${nome} removido(a) da meta (não havia depósitos confirmados para estornar).`)
        } else {
          toast.aviso(`${nome} removido(a) da meta. Os depósitos foram mantidos.`)
        }
      } catch (err) {
        setErroParticipante(err.message || 'Erro ao remover participante.')
        setConfirmacao(null)
        setDesfazerDepositos(false)
      } finally {
        setRemovendoId(null)
      }
    }

    if (confirmacao.tipo === 'cancelarMeta') {
      setErro('')
      setCancelando(true)
      try {
        const atualizada = await metaApi.cancelar(metaId)
        setMeta(atualizada)
        toast.aviso('Meta cancelada.')
        setConfirmacao(null)
      } catch (err) {
        setErro(err.message || 'Erro ao cancelar meta.')
        setConfirmacao(null)
      } finally {
        setCancelando(false)
      }
    }
  }

  function handleExportarPdf() {
    window.print()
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

  const anosDisponiveis = []
  for (let a = hoje.getFullYear() + 1; a >= hoje.getFullYear() - 3; a--) {
    anosDisponiveis.push(a)
  }

  const nomeMesSelecionado = MESES.find((m) => m.valor === mesExtrato)?.label || mesExtrato

  // Separa estornos agrupados dos itens avulsos para evitar duplicação
  const estornosAgrupados = extrato?.estornosAgrupados || []
  const idsEmLote = new Set(
    estornosAgrupados.flatMap((lote) => (lote.itens || []).map((i) => i.id))
  )
  const itensRestantes = (extrato?.itens || []).filter((item) => !idsEmLote.has(item.id))
  const temMovimentacoes = estornosAgrupados.length > 0 || itensRestantes.length > 0

  return (
    <div style={styles.page} className="meta-detalhe-page">
      <style>{`
        @media print {
          body {
            background: #ffffff !important;
            color: #0f172a !important;
          }
          .no-print {
            display: none !important;
          }
          .meta-detalhe-page {
            background: #ffffff !important;
            color: #0f172a !important;
            padding: 0 !important;
          }
          .print-card {
            background: #ffffff !important;
            border: 1px solid #cbd5e1 !important;
            color: #0f172a !important;
            break-inside: avoid;
          }
          .print-card h1,
          .print-card h2,
          .print-card strong,
          .print-card td,
          .print-card th {
            color: #0f172a !important;
          }
          .print-muted {
            color: #475569 !important;
          }
          .comprovante-overlay {
            position: static !important;
            background: #ffffff !important;
            backdrop-filter: none !important;
            padding: 0 !important;
          }
          .comprovante-modal {
            max-width: 100% !important;
            box-shadow: none !important;
            border: 1px solid #cbd5e1 !important;
            background: #ffffff !important;
            color: #0f172a !important;
          }
          .comprovante-modal * {
            color: #0f172a !important;
            border-color: #cbd5e1 !important;
          }
        }
      `}</style>

      <div
        style={styles.container}
        className={comprovanteEstorno ? 'no-print' : undefined}
      >
        <div style={styles.topBar} className="no-print">
          <button type="button" onClick={onVoltar} style={styles.backBtn}>
            ← Voltar para metas
          </button>
          <div style={styles.topActions}>
            <button
              type="button"
              onClick={handleExportarPdf}
              style={styles.pdfBtn}
            >
              Exportar PDF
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
        </div>

        {erro && <div style={styles.erro} className="no-print">{erro}</div>}

        <div style={styles.resumoCard} className="print-card">
          <div style={styles.resumoHeader}>
            <div>
              <h1 style={styles.title}>{meta.titulo}</h1>
              <p style={styles.pix} className="print-muted">Chave PIX: {meta.chavePix}</p>
            </div>
            <div style={styles.badgesGroup}>
              {meta.tipoMeta === 'PARCELADA_POR_PRAZO' && (
                <span style={styles.badgeTipo}>
                  Prazo{meta.dataAlvo ? ` · até ${formatarDataCurta(meta.dataAlvo)}` : ''}
                  {meta.frequencia ? ` · ${LABEL_FREQUENCIA[meta.frequencia] || meta.frequencia}` : ''}
                </span>
              )}
              <span style={styles.badge}>{meta.status}</span>
            </div>
          </div>

          <div style={styles.metricas}>
            <div>
              <span style={styles.metricaLabel} className="print-muted">Acumulado</span>
              <strong style={styles.metricaVerde}>
                {formatarMoeda(meta.valorAcumulado)}
              </strong>
            </div>
            <div>
              <span style={styles.metricaLabel} className="print-muted">Valor Alvo</span>
              <strong style={styles.metricaValor}>
                {formatarMoeda(meta.valorAlvo)}
              </strong>
            </div>
            <div>
              <span style={styles.metricaLabel} className="print-muted">Progresso</span>
              <strong style={styles.metricaValor}>
                {formatarPercentual(percentual)} ({meta.linhasConfirmadas}/{meta.totalLinhas})
              </strong>
            </div>
          </div>

          <div style={styles.progressTrack}>
            <div style={{ ...styles.progressFill, width: `${percentual}%` }} />
          </div>
        </div>

        <div style={styles.participantesCard} className="no-print">
          <div style={styles.participantesHeader}>
            <h2 style={styles.participantesTitle}>
              Participantes ({participantes.length})
            </h2>
          </div>

          {participantes.length > 0 && (
            <div style={styles.participantesLista}>
              {participantes.map((p, index) => {
                const participanteId = p.usuarioId || p.id
                const ehDono = participanteId === meta.donoId
                const emRemocao = removendoId === participanteId
                return (
                  <span key={participanteId || index} style={styles.participanteBadge}>
                    <span>{p.nome || p.username || p.email || p.usuarioId}</span>
                    {meta.status !== 'CANCELADA' && participanteId && !ehDono && (
                      <button
                        type="button"
                        disabled={emRemocao}
                        onClick={() => handleRemoverParticipante(p)}
                        style={styles.removeParticipanteBtn}
                        title="Remover participante"
                      >
                        {emRemocao ? '…' : '×'}
                      </button>
                    )}
                  </span>
                )
              })}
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

        {/* Extrato Mensal (Auditoria) */}
        <section style={styles.extratoCard} className="print-card">
          <div style={styles.extratoHeader}>
            <div>
              <h2 style={styles.sectionTitle}>
                Extrato Mensal — {nomeMesSelecionado}/{anoExtrato}
              </h2>
              <p style={styles.extratoSub} className="print-muted">
                Histórico de depósitos confirmados e desfeitos registrado na auditoria.
              </p>
            </div>

            <div style={styles.extratoFiltros} className="no-print">
              <select
                value={mesExtrato}
                onChange={(e) => setMesExtrato(Number(e.target.value))}
                style={styles.select}
              >
                {MESES.map((m) => (
                  <option key={m.valor} value={m.valor}>
                    {m.label}
                  </option>
                ))}
              </select>
              <select
                value={anoExtrato}
                onChange={(e) => setAnoExtrato(Number(e.target.value))}
                style={styles.select}
              >
                {anosDisponiveis.map((ano) => (
                  <option key={ano} value={ano}>
                    {ano}
                  </option>
                ))}
              </select>
            </div>
          </div>

          {erroExtrato && <div style={styles.msgErro}>{erroExtrato}</div>}

          {carregandoExtrato ? (
            <p style={styles.extratoEstado}>Carregando extrato...</p>
          ) : extrato ? (
            <>
              <div style={styles.extratoResumoGrid}>
                <div style={styles.extratoResumoItem} className="print-card">
                  <span style={styles.metricaLabel} className="print-muted">
                    Confirmado ({extrato.quantidadeConfirmados})
                  </span>
                  <strong style={styles.metricaVerde}>
                    {formatarMoeda(extrato.totalConfirmado)}
                  </strong>
                </div>
                <div style={styles.extratoResumoItem} className="print-card">
                  <span style={styles.metricaLabel} className="print-muted">
                    Desfeito ({extrato.quantidadeDesfeitos})
                  </span>
                  <strong style={styles.metricaVermelha}>
                    {formatarMoeda(extrato.totalDesfeito)}
                  </strong>
                </div>
                <div style={styles.extratoResumoItem} className="print-card">
                  <span style={styles.metricaLabel} className="print-muted">
                    Saldo Líquido do Mês
                  </span>
                  <strong style={styles.metricaValor}>
                    {formatarMoeda(extrato.saldoLiquido)}
                  </strong>
                </div>
              </div>

              {temMovimentacoes ? (
                <>
                  {estornosAgrupados.length > 0 && (
                    <div style={styles.estornosLoteWrapper}>
                      {estornosAgrupados.map((lote) => (
                        <div
                          key={lote.loteEstornoId}
                          style={styles.estornoLoteCard}
                          className="print-card"
                        >
                          <div style={styles.estornoLoteHeader}>
                            <div>
                              <span style={styles.estornoLoteBadge}>
                                ESTORNO — {lote.parceiroNome || 'Parceiro'}
                              </span>
                              <span style={styles.estornoLoteMeta} className="print-muted">
                                {formatarDataHora(lote.ocorridoEm)} · {lote.quantidadeParcelas}{' '}
                                {lote.quantidadeParcelas === 1 ? 'depósito' : 'depósitos'}
                              </span>
                            </div>
                            <strong style={styles.estornoLoteTotal}>
                              - {formatarMoeda(lote.valorTotalEstornado)}
                            </strong>
                          </div>

                          <div style={styles.tableWrapper}>
                            <table style={styles.table}>
                              <tbody>
                                {(lote.itens || []).map((item) => (
                                  <tr key={item.id} style={styles.tr}>
                                    <td style={{ ...styles.td, paddingLeft: '1.5rem' }}>
                                      #{item.linhaNumero}
                                    </td>
                                    <td style={styles.td}>
                                      {item.usuarioNome || lote.parceiroNome || 'Parceiro'}
                                    </td>
                                    <td style={styles.td}>
                                      <span style={styles.acaoDesfeito}>Estornado</span>
                                    </td>
                                    <td
                                      style={{
                                        ...styles.td,
                                        textAlign: 'right',
                                        fontWeight: 600,
                                        color: '#fca5a5',
                                      }}
                                    >
                                      - {formatarMoeda(item.valor)}
                                    </td>
                                  </tr>
                                ))}
                              </tbody>
                            </table>
                          </div>
                        </div>
                      ))}
                    </div>
                  )}

                  {itensRestantes.length > 0 && (
                    <div style={styles.tableWrapper}>
                      <table style={styles.table}>
                        <thead>
                          <tr>
                            <th style={styles.th}>Data/Hora</th>
                            <th style={styles.th}>Linha</th>
                            <th style={styles.th}>Participante</th>
                            <th style={styles.th}>Ação</th>
                            <th style={{ ...styles.th, textAlign: 'right' }}>Valor</th>
                          </tr>
                        </thead>
                        <tbody>
                          {itensRestantes.map((item) => {
                            const confirmado = item.acao === 'DEPOSITO_CONFIRMADO'
                            return (
                              <tr key={item.id} style={styles.tr}>
                                <td style={styles.td}>{formatarDataHora(item.ocorridoEm)}</td>
                                <td style={styles.td}>#{item.linhaNumero}</td>
                                <td style={styles.td}>{item.usuarioNome || 'Usuário'}</td>
                                <td style={styles.td}>
                                  <span
                                    style={
                                      confirmado
                                        ? styles.acaoConfirmado
                                        : styles.acaoDesfeito
                                    }
                                  >
                                    {confirmado ? 'Confirmado' : 'Desfeito'}
                                  </span>
                                </td>
                                <td
                                  style={{
                                    ...styles.td,
                                    textAlign: 'right',
                                    fontWeight: 600,
                                    color: confirmado ? '#10b981' : '#fca5a5',
                                  }}
                                >
                                  {confirmado ? '+' : '-'} {formatarMoeda(item.valor)}
                                </td>
                              </tr>
                            )
                          })}
                        </tbody>
                      </table>
                    </div>
                  )}
                </>
              ) : (
                <p style={styles.extratoEstado}>
                  Nenhuma movimentação registrada em {nomeMesSelecionado}/{anoExtrato}.
                </p>
              )}
            </>
          ) : null}
        </section>

        <section style={styles.section} className="no-print">
          <h2 style={styles.sectionTitle}>
            {meta.tipoMeta === 'PARCELADA_POR_PRAZO'
              ? 'Parcelas da Meta'
              : 'Tabela Progressiva'}
          </h2>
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

      <ModalConfirmacao
        aberto={Boolean(confirmacao)}
        titulo={confirmacao?.titulo}
        mensagem={confirmacao?.mensagem}
        textoConfirmar={
          confirmacao?.tipo === 'removerParticipante' && desfazerDepositos
            ? 'Remover e estornar depósitos'
            : confirmacao?.textoConfirmar
        }
        carregando={Boolean(removendoId) || cancelando}
        checkboxLabel={
          confirmacao?.tipo === 'removerParticipante'
            ? 'Também estornar e desfazer todos os depósitos confirmados por este participante (registra no extrato e gera comprovante em PDF).'
            : undefined
        }
        checkboxMarcado={desfazerDepositos}
        onCheckboxChange={setDesfazerDepositos}
        onConfirmar={executarConfirmacao}
        onCancelar={() => {
          setConfirmacao(null)
          setDesfazerDepositos(false)
        }}
      />

      {comprovanteEstorno && (
        <div
          style={styles.comprovanteOverlay}
          className="comprovante-overlay"
          onClick={() => setComprovanteEstorno(null)}
        >
          <div
            style={styles.comprovanteModal}
            className="comprovante-modal"
            onClick={(e) => e.stopPropagation()}
          >
            <div style={styles.comprovanteHeader}>
              <div>
                <h2 style={styles.comprovanteTitulo}>Comprovante de Estorno</h2>
                <p style={styles.comprovanteSub}>
                  Metas Família — Devolução de depósitos por remoção de participante
                </p>
              </div>
              <span style={styles.comprovanteBadge}>ESTORNADO</span>
            </div>

            <div style={styles.comprovanteInfoGrid}>
              <div>
                <span style={styles.metricaLabel}>Meta</span>
                <strong>{comprovanteEstorno.metaTitulo}</strong>
              </div>
              <div>
                <span style={styles.metricaLabel}>Chave PIX</span>
                <strong>{comprovanteEstorno.chavePix || '-'}</strong>
              </div>
              <div>
                <span style={styles.metricaLabel}>Participante removido</span>
                <strong>{comprovanteEstorno.participanteNome}</strong>
              </div>
              <div>
                <span style={styles.metricaLabel}>Responsável</span>
                <strong>{comprovanteEstorno.donoNome || '-'}</strong>
              </div>
              <div>
                <span style={styles.metricaLabel}>Data / Hora</span>
                <strong>{formatarDataHora(comprovanteEstorno.estornadoEm)}</strong>
              </div>
              <div>
                <span style={styles.metricaLabel}>Quantidade de depósitos</span>
                <strong>{comprovanteEstorno.quantidadeEstornos}</strong>
              </div>
            </div>

            <div style={styles.tableWrapper}>
              <table style={styles.table}>
                <thead>
                  <tr>
                    <th style={styles.th}>Linha estornada</th>
                    <th style={{ ...styles.th, textAlign: 'right' }}>Valor</th>
                  </tr>
                </thead>
                <tbody>
                  {comprovanteEstorno.itensEstornados.map((item) => (
                    <tr key={item.linhaNumero} style={styles.tr}>
                      <td style={styles.td}>#{item.linhaNumero}</td>
                      <td style={{ ...styles.td, textAlign: 'right', fontWeight: 600 }}>
                        {formatarMoeda(item.valor)}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            <div style={styles.comprovanteTotalBox}>
              <span>Total a devolver / estornado</span>
              <strong style={styles.comprovanteTotalValor}>
                {formatarMoeda(comprovanteEstorno.totalEstornado)}
              </strong>
            </div>

            <div style={styles.comprovanteAcoes} className="no-print">
              <button
                type="button"
                onClick={() => setComprovanteEstorno(null)}
                style={styles.backBtn}
              >
                Fechar
              </button>
              <button
                type="button"
                onClick={() => window.print()}
                style={styles.pdfBtn}
              >
                Imprimir / Salvar PDF
              </button>
            </div>
          </div>
        </div>
      )}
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
  topActions: {
    display: 'flex',
    gap: '0.6rem',
    alignItems: 'center',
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
  pdfBtn: {
    padding: '0.55rem 0.95rem',
    borderRadius: '8px',
    border: '1px solid rgba(56, 189, 248, 0.5)',
    backgroundColor: 'rgba(56, 189, 248, 0.14)',
    color: '#7dd3fc',
    cursor: 'pointer',
    fontWeight: 600,
    fontSize: '0.85rem',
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
  badgesGroup: {
    display: 'flex',
    gap: '0.5rem',
    alignItems: 'center',
    flexWrap: 'wrap',
  },
  badgeTipo: {
    fontSize: '0.75rem',
    fontWeight: 700,
    padding: '0.25rem 0.65rem',
    borderRadius: '999px',
    backgroundColor: 'rgba(56, 189, 248, 0.14)',
    color: '#7dd3fc',
    border: '1px solid rgba(56, 189, 248, 0.4)',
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
  metricaVermelha: {
    color: '#f87171',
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
    marginBottom: '1.25rem',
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
    display: 'inline-flex',
    alignItems: 'center',
    gap: '0.4rem',
    padding: '0.3rem 0.7rem',
    borderRadius: '999px',
    backgroundColor: '#0f172a',
    border: '1px solid #334155',
    color: '#cbd5e1',
    fontSize: '0.82rem',
  },
  removeParticipanteBtn: {
    border: 'none',
    background: 'transparent',
    color: '#f87171',
    fontSize: '1rem',
    lineHeight: 1,
    cursor: 'pointer',
    padding: 0,
    fontWeight: 700,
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
  select: {
    padding: '0.5rem 0.75rem',
    borderRadius: '8px',
    border: '1px solid #475569',
    backgroundColor: '#0f172a',
    color: '#f8fafc',
    fontSize: '0.88rem',
    outline: 'none',
    cursor: 'pointer',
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
  extratoCard: {
    backgroundColor: '#1e293b',
    border: '1px solid #334155',
    borderRadius: '12px',
    padding: '1.25rem 1.5rem',
    marginBottom: '2rem',
  },
  extratoHeader: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'flex-start',
    gap: '1rem',
    flexWrap: 'wrap',
    marginBottom: '1rem',
  },
  extratoSub: {
    margin: '0.25rem 0 0',
    color: '#94a3b8',
    fontSize: '0.84rem',
  },
  extratoFiltros: {
    display: 'flex',
    gap: '0.5rem',
    flexWrap: 'wrap',
  },
  extratoResumoGrid: {
    display: 'grid',
    gridTemplateColumns: 'repeat(auto-fit, minmax(170px, 1fr))',
    gap: '0.85rem',
    marginBottom: '1.15rem',
  },
  extratoResumoItem: {
    backgroundColor: '#0f172a',
    border: '1px solid #334155',
    borderRadius: '10px',
    padding: '0.85rem 1rem',
  },
  estornosLoteWrapper: {
    display: 'flex',
    flexDirection: 'column',
    gap: '0.85rem',
    marginBottom: '1.15rem',
  },
  estornoLoteCard: {
    backgroundColor: 'rgba(239, 68, 68, 0.08)',
    border: '1px solid rgba(239, 68, 68, 0.35)',
    borderRadius: '10px',
    overflow: 'hidden',
  },
  estornoLoteHeader: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
    gap: '0.75rem',
    flexWrap: 'wrap',
    padding: '0.75rem 1rem',
    backgroundColor: 'rgba(239, 68, 68, 0.14)',
    borderBottom: '1px solid rgba(239, 68, 68, 0.28)',
  },
  estornoLoteBadge: {
    display: 'inline-block',
    fontSize: '0.76rem',
    fontWeight: 700,
    color: '#fca5a5',
    marginRight: '0.65rem',
  },
  estornoLoteMeta: {
    fontSize: '0.8rem',
    color: '#cbd5e1',
  },
  estornoLoteTotal: {
    color: '#f87171',
    fontSize: '1.02rem',
    fontWeight: 700,
  },
  tableWrapper: {
    overflowX: 'auto',
  },
  table: {
    width: '100%',
    borderCollapse: 'collapse',
    fontSize: '0.88rem',
  },
  th: {
    textAlign: 'left',
    padding: '0.65rem 0.75rem',
    borderBottom: '1px solid #334155',
    color: '#94a3b8',
    fontWeight: 600,
    whiteSpace: 'nowrap',
  },
  tr: {
    borderBottom: '1px solid rgba(51, 65, 85, 0.6)',
  },
  td: {
    padding: '0.65rem 0.75rem',
    color: '#e2e8f0',
    whiteSpace: 'nowrap',
  },
  acaoConfirmado: {
    display: 'inline-block',
    padding: '0.18rem 0.55rem',
    borderRadius: '999px',
    fontSize: '0.75rem',
    fontWeight: 700,
    backgroundColor: 'rgba(16, 185, 129, 0.15)',
    color: '#6ee7b7',
  },
  acaoDesfeito: {
    display: 'inline-block',
    padding: '0.18rem 0.55rem',
    borderRadius: '999px',
    fontSize: '0.75rem',
    fontWeight: 700,
    backgroundColor: 'rgba(239, 68, 68, 0.15)',
    color: '#fca5a5',
  },
  extratoEstado: {
    color: '#94a3b8',
    fontSize: '0.9rem',
    margin: '0.5rem 0 0',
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
  comprovanteOverlay: {
    position: 'fixed',
    inset: 0,
    backgroundColor: 'rgba(2, 6, 23, 0.78)',
    backdropFilter: 'blur(4px)',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    padding: '1rem',
    zIndex: 1100,
  },
  comprovanteModal: {
    width: '100%',
    maxWidth: '620px',
    maxHeight: '90vh',
    overflowY: 'auto',
    backgroundColor: '#1e293b',
    border: '1px solid #334155',
    borderRadius: '14px',
    padding: '1.5rem',
    boxShadow: '0 24px 60px rgba(0, 0, 0, 0.5)',
    color: '#f8fafc',
  },
  comprovanteHeader: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'flex-start',
    gap: '1rem',
    marginBottom: '1.25rem',
    flexWrap: 'wrap',
  },
  comprovanteTitulo: {
    margin: 0,
    fontSize: '1.3rem',
  },
  comprovanteSub: {
    margin: '0.25rem 0 0',
    color: '#94a3b8',
    fontSize: '0.85rem',
  },
  comprovanteBadge: {
    fontSize: '0.72rem',
    fontWeight: 700,
    padding: '0.25rem 0.65rem',
    borderRadius: '999px',
    backgroundColor: 'rgba(239, 68, 68, 0.15)',
    color: '#fca5a5',
    border: '1px solid rgba(239, 68, 68, 0.4)',
  },
  comprovanteInfoGrid: {
    display: 'grid',
    gridTemplateColumns: 'repeat(auto-fit, minmax(170px, 1fr))',
    gap: '0.9rem',
    padding: '1rem',
    borderRadius: '10px',
    backgroundColor: '#0f172a',
    border: '1px solid #334155',
    marginBottom: '1.1rem',
    fontSize: '0.88rem',
  },
  comprovanteTotalBox: {
    marginTop: '1rem',
    padding: '0.95rem 1.1rem',
    borderRadius: '10px',
    backgroundColor: 'rgba(239, 68, 68, 0.12)',
    border: '1px solid rgba(239, 68, 68, 0.35)',
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
    gap: '1rem',
    fontSize: '0.95rem',
    fontWeight: 600,
  },
  comprovanteTotalValor: {
    color: '#f87171',
    fontSize: '1.25rem',
  },
  comprovanteAcoes: {
    marginTop: '1.25rem',
    display: 'flex',
    justifyContent: 'flex-end',
    gap: '0.65rem',
  },
}
import { useState } from 'react'
import { formatarMoeda } from '../../../shared/utils/formatadores'

function obterPrimeiroNome(nomeCompleto) {
  if (!nomeCompleto) return ''
  return nomeCompleto.trim().split(/\s+/)[0]
}

export function TabelaProgressiva({
  linhas,
  statusMeta,
  processandoNumero,
  onAlternarLinha,
  chavePix,
}) {
  const [linhaSelecionada, setLinhaSelecionada] = useState(null)
  const [copiado, setCopiado] = useState(false)
  const desabilitada = statusMeta === 'CANCELADA'

  function fecharModal() {
    setLinhaSelecionada(null)
    setCopiado(false)
  }

  function handleConfirmarModal() {
    if (!linhaSelecionada) return
    const linha = linhaSelecionada
    fecharModal()
    onAlternarLinha(linha)
  }

  async function handleCopiarPix() {
    if (!chavePix) return
    try {
      await navigator.clipboard.writeText(chavePix)
      setCopiado(true)
      setTimeout(() => setCopiado(false), 2000)
    } catch {
      setCopiado(false)
    }
  }

  return (
    <>
      <div style={styles.grid}>
        {linhas.map((linha) => {
          const confirmada = Boolean(linha.confirmada)
          const carregando = processandoNumero === linha.numero
          const autorNome =
            linha.depositadoPorNome ||
            linha.confirmadoPorNome ||
            linha.depositadoPor ||
            ''

          return (
            <button
              key={linha.id || linha.numero}
              type="button"
              disabled={desabilitada || carregando}
              onClick={() => setLinhaSelecionada(linha)}
              style={{
                ...styles.celula,
                ...(confirmada ? styles.celulaConfirmada : styles.celulaPendente),
                ...(desabilitada ? styles.celulaDesabilitada : {}),
              }}
              title={
                confirmada
                  ? `Linha ${linha.numero} confirmada${
                      autorNome ? ` por ${autorNome}` : ''
                    } — clique para desfazer`
                  : `Linha ${linha.numero} — clique para confirmar depósito`
              }
            >
              <span style={styles.numero}>#{linha.numero}</span>
              <strong style={styles.valor}>
                {carregando ? '...' : formatarMoeda(linha.valorDeposito)}
              </strong>
              <span style={styles.acumulado}>
                Acum.: {formatarMoeda(linha.valorAcumuladoTeorico)}
              </span>
              {confirmada && autorNome && (
                <span style={styles.autor}>
                  Por: {obterPrimeiroNome(autorNome)}
                </span>
              )}
            </button>
          )
        })}
      </div>

      {linhaSelecionada && (
        <div style={styles.overlay} onClick={fecharModal}>
          <div style={styles.modal} onClick={(e) => e.stopPropagation()}>
            <h3 style={styles.modalTitle}>
              {linhaSelecionada.confirmada
                ? 'Desfazer depósito?'
                : 'Confirma o PIX?'}
            </h3>

            <p style={styles.modalText}>
              {linhaSelecionada.confirmada
                ? `Deseja desfazer o pagamento da linha #${linhaSelecionada.numero} no valor de `
                : `Você confirma que realizou o PIX da linha #${linhaSelecionada.numero} no valor de `}
              <strong style={styles.modalValor}>
                {formatarMoeda(linhaSelecionada.valorDeposito)}
              </strong>
              {linhaSelecionada.confirmada &&
              (linhaSelecionada.depositadoPorNome ||
                linhaSelecionada.confirmadoPorNome ||
                linhaSelecionada.depositadoPor)
                ? ` (confirmado por ${
                    linhaSelecionada.depositadoPorNome ||
                    linhaSelecionada.confirmadoPorNome ||
                    linhaSelecionada.depositadoPor
                  })`
                : ''}
              ?
            </p>

            {chavePix && !linhaSelecionada.confirmada && (
              <div style={styles.pixBox}>
                <span style={styles.pixTexto}>{chavePix}</span>
                <button
                  type="button"
                  onClick={handleCopiarPix}
                  style={copiado ? styles.copiadoBtn : styles.copiarBtn}
                >
                  {copiado ? 'Copiado!' : 'Copiar PIX'}
                </button>
              </div>
            )}

            <div style={styles.modalActions}>
              <button
                type="button"
                onClick={fecharModal}
                style={styles.cancelBtn}
              >
                Cancelar
              </button>
              <button
                type="button"
                onClick={handleConfirmarModal}
                style={
                  linhaSelecionada.confirmada
                    ? styles.desfazerBtn
                    : styles.confirmBtn
                }
              >
                {linhaSelecionada.confirmada
                  ? 'Sim, desfazer'
                  : 'Sim, confirmar PIX'}
              </button>
            </div>
          </div>
        </div>
      )}
    </>
  )
}

const styles = {
  grid: {
    display: 'grid',
    gridTemplateColumns: 'repeat(auto-fill, minmax(120px, 1fr))',
    gap: '0.75rem',
  },
  celula: {
    display: 'flex',
    flexDirection: 'column',
    alignItems: 'center',
    justifyContent: 'center',
    gap: '0.25rem',
    padding: '0.85rem 0.5rem',
    borderRadius: '10px',
    cursor: 'pointer',
    transition: 'transform 0.12s, background-color 0.2s, border-color 0.2s',
    fontFamily: 'inherit',
  },
  celulaPendente: {
    backgroundColor: '#1e293b',
    border: '1px solid #334155',
    color: '#f8fafc',
  },
  celulaConfirmada: {
    backgroundColor: 'rgba(16, 185, 129, 0.2)',
    border: '1px solid #10b981',
    color: '#6ee7b7',
  },
  celulaDesabilitada: {
    opacity: 0.55,
    cursor: 'not-allowed',
  },
  numero: {
    fontSize: '0.72rem',
    color: '#94a3b8',
  },
  valor: {
    fontSize: '1.05rem',
  },
  acumulado: {
    fontSize: '0.7rem',
    color: '#94a3b8',
  },
  autor: {
    marginTop: '0.15rem',
    fontSize: '0.68rem',
    fontWeight: 600,
    color: '#a7f3d0',
    backgroundColor: 'rgba(16, 185, 129, 0.18)',
    padding: '0.12rem 0.45rem',
    borderRadius: '999px',
    maxWidth: '100%',
    overflow: 'hidden',
    textOverflow: 'ellipsis',
    whiteSpace: 'nowrap',
  },
  overlay: {
    position: 'fixed',
    inset: 0,
    backgroundColor: 'rgba(15, 23, 42, 0.8)',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    padding: '1rem',
    zIndex: 1000,
  },
  modal: {
    width: '100%',
    maxWidth: '420px',
    backgroundColor: '#1e293b',
    borderRadius: '12px',
    padding: '1.5rem',
    border: '1px solid #334155',
    boxShadow: '0 20px 35px rgba(0, 0, 0, 0.5)',
  },
  modalTitle: {
    margin: '0 0 0.75rem',
    color: '#f8fafc',
    fontSize: '1.2rem',
  },
  modalText: {
    margin: '0 0 1rem',
    color: '#cbd5e1',
    fontSize: '0.95rem',
    lineHeight: 1.5,
  },
  modalValor: {
    color: '#10b981',
  },
  pixBox: {
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'space-between',
    gap: '0.75rem',
    padding: '0.65rem 0.85rem',
    marginBottom: '1.25rem',
    borderRadius: '8px',
    backgroundColor: '#0f172a',
    border: '1px solid #334155',
  },
  pixTexto: {
    color: '#e2e8f0',
    fontSize: '0.88rem',
    wordBreak: 'break-all',
  },
  copiarBtn: {
    padding: '0.45rem 0.8rem',
    borderRadius: '6px',
    border: '1px solid #475569',
    backgroundColor: '#1e293b',
    color: '#f8fafc',
    fontSize: '0.8rem',
    fontWeight: 600,
    cursor: 'pointer',
    whiteSpace: 'nowrap',
  },
  copiadoBtn: {
    padding: '0.45rem 0.8rem',
    borderRadius: '6px',
    border: '1px solid #10b981',
    backgroundColor: 'rgba(16, 185, 129, 0.2)',
    color: '#6ee7b7',
    fontSize: '0.8rem',
    fontWeight: 600,
    cursor: 'pointer',
    whiteSpace: 'nowrap',
  },
  modalActions: {
    display: 'flex',
    justifyContent: 'flex-end',
    gap: '0.75rem',
  },
  cancelBtn: {
    padding: '0.6rem 1rem',
    borderRadius: '8px',
    border: '1px solid #475569',
    backgroundColor: 'transparent',
    color: '#cbd5e1',
    cursor: 'pointer',
    fontWeight: 600,
  },
  confirmBtn: {
    padding: '0.6rem 1.15rem',
    borderRadius: '8px',
    border: 'none',
    backgroundColor: '#10b981',
    color: '#0f172a',
    cursor: 'pointer',
    fontWeight: 700,
  },
  desfazerBtn: {
    padding: '0.6rem 1.15rem',
    borderRadius: '8px',
    border: '1px solid rgba(239, 68, 68, 0.5)',
    backgroundColor: 'rgba(239, 68, 68, 0.2)',
    color: '#fca5a5',
    cursor: 'pointer',
    fontWeight: 700,
  },
}
import { useState } from 'react'
import { metaApi } from '../api/metaApi'
import { parseValorDigitado } from '../../../shared/utils/formatadores'

const FREQUENCIAS = [
  { valor: 'MENSAL', label: 'Mensal' },
  { valor: 'QUINZENAL', label: 'Quinzenal' },
  { valor: 'SEMANAL', label: 'Semanal' },
]

function obterDataMinima() {
  const amanha = new Date()
  amanha.setDate(amanha.getDate() + 1)
  return amanha.toISOString().split('T')[0]
}

export function CriarMetaModal({ aberto, onFechar, onCriada }) {
  const [titulo, setTitulo] = useState('')
  const [chavePix, setChavePix] = useState('')
  const [valorTexto, setValorTexto] = useState('')
  const [tipoMeta, setTipoMeta] = useState('PROGRESSIVA')
  const [dataAlvo, setDataAlvo] = useState('')
  const [frequencia, setFrequencia] = useState('MENSAL')
  const [valorDivididoPorParticipante, setValorDivididoPorParticipante] = useState(false)
  const [erro, setErro] = useState('')
  const [enviando, setEnviando] = useState(false)

  if (!aberto) {
    return null
  }

  const ehProgressiva = tipoMeta === 'PROGRESSIVA'
  const ehParcelada = tipoMeta === 'PARCELADA_POR_PRAZO'
  const ehDivisaoIgual = tipoMeta === 'DIVISAO_IGUAL'

  function resetarFormulario() {
    setTitulo('')
    setChavePix('')
    setValorTexto('')
    setTipoMeta('PROGRESSIVA')
    setDataAlvo('')
    setFrequencia('MENSAL')
    setValorDivididoPorParticipante(false)
    setErro('')
  }

  async function handleSubmit(event) {
    event.preventDefault()
    setErro('')

    const valorAlvo = parseValorDigitado(valorTexto)
    if (valorAlvo <= 0) {
      setErro('Informe um valor alvo maior que zero.')
      return
    }

    if (ehParcelada && !dataAlvo) {
      setErro('Informe a data alvo para a meta parcelada.')
      return
    }

    const payload = {
      titulo: titulo.trim(),
      chavePix: chavePix.trim(),
      valorAlvo,
      tipoMeta,
      valorDivididoPorParticipante: ehDivisaoIgual ? true : valorDivididoPorParticipante,
      ...(ehParcelada && {
        dataAlvo,
        frequencia,
      }),
    }

    setEnviando(true)
    try {
      const novaMeta = await metaApi.criar(payload)
      resetarFormulario()
      onCriada(novaMeta)
    } catch (err) {
      setErro(err.message || 'Erro ao criar meta.')
    } finally {
      setEnviando(false)
    }
  }

  function obterDescricaoModo() {
    if (ehParcelada) {
      return 'As parcelas são geradas automaticamente conforme a data alvo e a frequência escolhida.'
    }
    if (ehDivisaoIgual) {
      return 'Sem prazo fixo: o valor alvo é dividido igualmente entre os participantes e recalculado quando alguém entra ou sai.'
    }
    return 'A tabela progressiva é gerada automaticamente começando em R$ 1,00 de 1 em 1 até atingir o valor alvo exato.'
  }

  return (
    <div style={styles.overlay}>
      <div style={styles.modal}>
        <div style={styles.header}>
          <h2 style={styles.title}>Nova Meta Familiar</h2>
          <button type="button" onClick={onFechar} style={styles.closeBtn}>
            ×
          </button>
        </div>

        <p style={styles.hint}>{obterDescricaoModo()}</p>

        {erro && <div style={styles.erro}>{erro}</div>}

        <form onSubmit={handleSubmit} style={styles.form}>
          <div style={styles.field}>
            <label style={styles.label}>Modo da meta</label>
            <div style={styles.modoGrid}>
              <button
                type="button"
                onClick={() => setTipoMeta('PROGRESSIVA')}
                style={{
                  ...styles.modoBtn,
                  ...(ehProgressiva ? styles.modoBtnAtivo : {}),
                }}
              >
                Progressiva
              </button>
              <button
                type="button"
                onClick={() => setTipoMeta('PARCELADA_POR_PRAZO')}
                style={{
                  ...styles.modoBtn,
                  ...(ehParcelada ? styles.modoBtnAtivo : {}),
                }}
              >
                Parcelada por Prazo
              </button>
              <button
                type="button"
                onClick={() => setTipoMeta('DIVISAO_IGUAL')}
                style={{
                  ...styles.modoBtn,
                  ...(ehDivisaoIgual ? styles.modoBtnAtivo : {}),
                }}
              >
                Divisão Igual
              </button>
            </div>
          </div>

          <div style={styles.field}>
            <label style={styles.label}>Título da meta</label>
            <input
              type="text"
              value={titulo}
              onChange={(e) => setTitulo(e.target.value)}
              placeholder={
                ehDivisaoIgual
                  ? 'ex: Churrasco da família'
                  : ehParcelada
                    ? 'ex: Férias em Família'
                    : 'ex: Reforma da casa'
              }
              maxLength={140}
              required
              style={styles.input}
            />
          </div>

          <div style={styles.field}>
            <label style={styles.label}>Chave PIX</label>
            <input
              type="text"
              value={chavePix}
              onChange={(e) => setChavePix(e.target.value)}
              placeholder="CPF, e-mail, telefone ou chave aleatória"
              maxLength={160}
              required
              style={styles.input}
            />
          </div>

          <div style={styles.field}>
            <label style={styles.label}>Valor alvo (R$)</label>
            <input
              type="text"
              value={valorTexto}
              onChange={(e) => setValorTexto(e.target.value)}
              placeholder={ehParcelada ? 'ex: 20000 ou 20000,00' : 'ex: 5000 ou 5000,00'}
              required
              style={styles.input}
            />
          </div>

          {ehParcelada && (
            <>
              <div style={styles.row}>
                <div style={{ ...styles.field, flex: 1 }}>
                  <label style={styles.label}>Data alvo</label>
                  <input
                    type="date"
                    value={dataAlvo}
                    min={obterDataMinima()}
                    onChange={(e) => setDataAlvo(e.target.value)}
                    required
                    style={styles.input}
                  />
                </div>

                <div style={{ ...styles.field, flex: 1 }}>
                  <label style={styles.label}>Frequência</label>
                  <select
                    value={frequencia}
                    onChange={(e) => setFrequencia(e.target.value)}
                    style={styles.input}
                  >
                    {FREQUENCIAS.map((f) => (
                      <option key={f.valor} value={f.valor}>
                        {f.label}
                      </option>
                    ))}
                  </select>
                </div>
              </div>

              <label style={styles.checkboxLabel}>
                <input
                  type="checkbox"
                  checked={valorDivididoPorParticipante}
                  onChange={(e) => setValorDivididoPorParticipante(e.target.checked)}
                  style={styles.checkbox}
                />
                <span>Dividir o valor alvo entre os participantes</span>
              </label>
            </>
          )}

          <div style={styles.actions}>
            <button type="button" onClick={onFechar} style={styles.cancelBtn}>
              Cancelar
            </button>
            <button type="submit" disabled={enviando} style={styles.submitBtn}>
              {enviando ? 'Criando...' : 'Criar meta'}
            </button>
          </div>
        </form>
      </div>
    </div>
  )
}

const styles = {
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
    maxWidth: '520px',
    maxHeight: '92vh',
    overflowY: 'auto',
    backgroundColor: '#1e293b',
    borderRadius: '12px',
    padding: '1.5rem',
    border: '1px solid #334155',
    boxShadow: '0 20px 35px rgba(0, 0, 0, 0.5)',
  },
  header: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: '0.5rem',
  },
  title: {
    margin: 0,
    color: '#f8fafc',
    fontSize: '1.25rem',
  },
  closeBtn: {
    background: 'transparent',
    border: 'none',
    color: '#94a3b8',
    fontSize: '1.5rem',
    cursor: 'pointer',
    lineHeight: 1,
  },
  hint: {
    margin: '0 0 1rem',
    color: '#94a3b8',
    fontSize: '0.85rem',
  },
  erro: {
    padding: '0.65rem 0.85rem',
    borderRadius: '8px',
    backgroundColor: 'rgba(239, 68, 68, 0.15)',
    border: '1px solid #ef4444',
    color: '#fca5a5',
    fontSize: '0.85rem',
    marginBottom: '1rem',
  },
  form: {
    display: 'flex',
    flexDirection: 'column',
    gap: '0.9rem',
  },
  field: {
    display: 'flex',
    flexDirection: 'column',
    gap: '0.35rem',
  },
  row: {
    display: 'flex',
    gap: '0.75rem',
    flexWrap: 'wrap',
  },
  modoGrid: {
    display: 'grid',
    gridTemplateColumns: 'repeat(3, 1fr)',
    gap: '0.5rem',
  },
  modoBtn: {
    padding: '0.6rem 0.65rem',
    borderRadius: '8px',
    border: '1px solid #475569',
    backgroundColor: '#0f172a',
    color: '#cbd5e1',
    cursor: 'pointer',
    fontSize: '0.82rem',
    fontWeight: 600,
    textAlign: 'center',
  },
  modoBtnAtivo: {
    borderColor: '#10b981',
    backgroundColor: 'rgba(16, 185, 129, 0.16)',
    color: '#6ee7b7',
  },
  label: {
    color: '#cbd5e1',
    fontSize: '0.85rem',
    fontWeight: 500,
  },
  input: {
    padding: '0.7rem 0.85rem',
    borderRadius: '8px',
    border: '1px solid #475569',
    backgroundColor: '#0f172a',
    color: '#f8fafc',
    fontSize: '0.95rem',
    outline: 'none',
    width: '100%',
    boxSizing: 'border-box',
  },
  checkboxLabel: {
    display: 'flex',
    alignItems: 'center',
    gap: '0.55rem',
    color: '#cbd5e1',
    fontSize: '0.85rem',
    cursor: 'pointer',
  },
  checkbox: {
    width: '16px',
    height: '16px',
    accentColor: '#10b981',
    cursor: 'pointer',
  },
  actions: {
    display: 'flex',
    justifyContent: 'flex-end',
    gap: '0.75rem',
    marginTop: '0.75rem',
  },
  cancelBtn: {
    padding: '0.65rem 1rem',
    borderRadius: '8px',
    border: '1px solid #475569',
    backgroundColor: 'transparent',
    color: '#cbd5e1',
    cursor: 'pointer',
    fontWeight: 600,
  },
  submitBtn: {
    padding: '0.65rem 1.25rem',
    borderRadius: '8px',
    border: 'none',
    backgroundColor: '#10b981',
    color: '#0f172a',
    cursor: 'pointer',
    fontWeight: 700,
  },
}
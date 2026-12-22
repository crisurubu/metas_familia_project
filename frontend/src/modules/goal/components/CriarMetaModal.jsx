import { useState } from 'react'
import { metaApi } from '../api/metaApi'
import { parseValorDigitado } from '../../../shared/utils/formatadores'

export function CriarMetaModal({ aberto, onFechar, onCriada }) {
  const [titulo, setTitulo] = useState('')
  const [chavePix, setChavePix] = useState('')
  const [valorTexto, setValorTexto] = useState('')
  const [erro, setErro] = useState('')
  const [enviando, setEnviando] = useState(false)

  if (!aberto) {
    return null
  }

  async function handleSubmit(event) {
    event.preventDefault()
    setErro('')

    const valorAlvo = parseValorDigitado(valorTexto)
    if (valorAlvo <= 0) {
      setErro('Informe um valor alvo maior que zero.')
      return
    }

    setEnviando(true)
    try {
      const novaMeta = await metaApi.criar({
        titulo: titulo.trim(),
        chavePix: chavePix.trim(),
        valorAlvo,
      })
      setTitulo('')
      setChavePix('')
      setValorTexto('')
      onCriada(novaMeta)
    } catch (err) {
      setErro(err.message || 'Erro ao criar meta.')
    } finally {
      setEnviando(false)
    }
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

        <p style={styles.hint}>
          A tabela progressiva é gerada automaticamente começando em R$ 1,00 de 1 em 1 até atingir o valor alvo exato.
        </p>

        {erro && <div style={styles.erro}>{erro}</div>}

        <form onSubmit={handleSubmit} style={styles.form}>
          <div style={styles.field}>
            <label style={styles.label}>Título da meta</label>
            <input
              type="text"
              value={titulo}
              onChange={(e) => setTitulo(e.target.value)}
              placeholder="ex: Reforma da casa"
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
              placeholder="ex: 5000 ou 5000,00"
              required
              style={styles.input}
            />
          </div>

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
    maxWidth: '460px',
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
export function ModalConfirmacao({
  aberto,
  titulo = 'Confirmar ação',
  mensagem,
  textoConfirmar = 'Confirmar',
  textoCancelar = 'Cancelar',
  variante = 'perigo', // 'perigo' | 'padrao'
  carregando = false,
  checkboxLabel,
  checkboxMarcado = false,
  onCheckboxChange,
  onConfirmar,
  onCancelar,
}) {
  if (!aberto) return null

  const corConfirmar =
    variante === 'perigo'
      ? { backgroundColor: '#ef4444', color: '#ffffff' }
      : { backgroundColor: '#10b981', color: '#0f172a' }

  return (
    <div style={styles.overlay} onClick={carregando ? undefined : onCancelar}>
      <div style={styles.modal} onClick={(e) => e.stopPropagation()}>
        <h3 style={styles.titulo}>{titulo}</h3>
        <p style={styles.mensagem}>{mensagem}</p>

        {checkboxLabel && (
          <label style={styles.checkboxRow}>
            <input
              type="checkbox"
              checked={checkboxMarcado}
              disabled={carregando}
              onChange={(e) => onCheckboxChange?.(e.target.checked)}
              style={styles.checkbox}
            />
            <span style={styles.checkboxText}>{checkboxLabel}</span>
          </label>
        )}

        <div style={styles.acoes}>
          <button
            type="button"
            disabled={carregando}
            onClick={onCancelar}
            style={styles.btnCancelar}
          >
            {textoCancelar}
          </button>
          <button
            type="button"
            disabled={carregando}
            onClick={onConfirmar}
            style={{ ...styles.btnConfirmar, ...corConfirmar }}
          >
            {carregando ? 'Processando...' : textoConfirmar}
          </button>
        </div>
      </div>
    </div>
  )
}

const styles = {
  overlay: {
    position: 'fixed',
    inset: 0,
    backgroundColor: 'rgba(2, 6, 23, 0.72)',
    backdropFilter: 'blur(4px)',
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
    border: '1px solid #334155',
    borderRadius: '14px',
    padding: '1.5rem',
    boxShadow: '0 20px 50px rgba(0, 0, 0, 0.45)',
    color: '#f8fafc',
    fontFamily: 'system-ui, -apple-system, sans-serif',
  },
  titulo: {
    margin: 0,
    fontSize: '1.15rem',
    fontWeight: 700,
  },
  mensagem: {
    margin: '0.65rem 0 1.15rem',
    color: '#cbd5e1',
    fontSize: '0.92rem',
    lineHeight: 1.5,
  },
  checkboxRow: {
    display: 'flex',
    alignItems: 'flex-start',
    gap: '0.6rem',
    marginBottom: '1.35rem',
    padding: '0.75rem 0.85rem',
    borderRadius: '8px',
    backgroundColor: 'rgba(239, 68, 68, 0.08)',
    border: '1px solid rgba(239, 68, 68, 0.3)',
    cursor: 'pointer',
  },
  checkbox: {
    marginTop: '0.18rem',
    accentColor: '#ef4444',
    cursor: 'pointer',
    flexShrink: 0,
  },
  checkboxText: {
    color: '#fca5a5',
    fontSize: '0.84rem',
    lineHeight: 1.4,
  },
  acoes: {
    display: 'flex',
    justifyContent: 'flex-end',
    gap: '0.65rem',
  },
  btnCancelar: {
    padding: '0.55rem 1rem',
    borderRadius: '8px',
    border: '1px solid #475569',
    backgroundColor: 'transparent',
    color: '#e2e8f0',
    fontWeight: 600,
    fontSize: '0.88rem',
    cursor: 'pointer',
  },
  btnConfirmar: {
    padding: '0.55rem 1.05rem',
    borderRadius: '8px',
    border: 'none',
    fontWeight: 700,
    fontSize: '0.88rem',
    cursor: 'pointer',
  },
}
const ESTILOS = {
  sucesso: {
    border: '1px solid rgba(34, 197, 94, 0.45)',
    background: '#0f1f16',
    accent: '#22c55e',
    titulo: 'Sucesso',
  },
  aviso: {
    border: '1px solid rgba(245, 158, 11, 0.5)',
    background: '#221a0d',
    accent: '#f59e0b',
    titulo: 'Atenção',
  },
  erro: {
    border: '1px solid rgba(239, 68, 68, 0.45)',
    background: '#221114',
    accent: '#ef4444',
    titulo: 'Erro',
  },
}

export function ToastContainer({ toasts, onClose }) {
  if (!toasts.length) return null

  return (
    <div
      style={{
        position: 'fixed',
        right: '20px',
        bottom: '20px',
        zIndex: 9999,
        display: 'flex',
        flexDirection: 'column',
        gap: '10px',
        maxWidth: '380px',
        width: 'calc(100vw - 40px)',
        pointerEvents: 'none',
      }}
    >
      {toasts.map((toast) => {
        const estilo = ESTILOS[toast.tipo] || ESTILOS.erro
        return (
          <div
            key={toast.id}
            role="alert"
            style={{
              pointerEvents: 'auto',
              background: estilo.background,
              border: estilo.border,
              borderLeft: `4px solid ${estilo.accent}`,
              borderRadius: '10px',
              padding: '12px 14px',
              color: '#f1f5f9',
              boxShadow: '0 10px 25px rgba(0, 0, 0, 0.45)',
              display: 'flex',
              alignItems: 'flex-start',
              justifyContent: 'space-between',
              gap: '12px',
              fontSize: '0.9rem',
              lineHeight: 1.4,
            }}
          >
            <div>
              <div
                style={{
                  fontWeight: 600,
                  color: estilo.accent,
                  fontSize: '0.78rem',
                  textTransform: 'uppercase',
                  letterSpacing: '0.04em',
                  marginBottom: '2px',
                }}
              >
                {toast.titulo || estilo.titulo}
              </div>
              <div>{toast.mensagem}</div>
            </div>
            <button
              type="button"
              onClick={() => onClose(toast.id)}
              aria-label="Fechar aviso"
              style={{
                background: 'transparent',
                border: 'none',
                color: '#94a3b8',
                cursor: 'pointer',
                fontSize: '1rem',
                lineHeight: 1,
                padding: '2px',
              }}
            >
              ×
            </button>
          </div>
        )
      })}
    </div>
  )
}
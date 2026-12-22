import { formatarMoeda, formatarPercentual } from '../../../shared/utils/formatadores'

export function MetaCard({ meta, onAbrir }) {
  const percentual = Math.min(100, Number(meta.percentualConcluido || 0))
  const participantes = meta.participantes || []
  const donoNome =
    meta.donoNome ||
    meta.donoUsername ||
    meta.dono?.nome ||
    meta.dono?.username ||
    '—'

  return (
    <div style={styles.card} onClick={() => onAbrir(meta.id)}>
      <div style={styles.top}>
        <h3 style={styles.title}>{meta.titulo}</h3>
        <span
          style={{
            ...styles.badge,
            ...(meta.status === 'CONCLUIDA'
              ? styles.badgeConcluida
              : meta.status === 'CANCELADA'
              ? styles.badgeCancelada
              : styles.badgeAtiva),
          }}
        >
          {meta.status}
        </span>
      </div>

      <div style={styles.valores}>
        <div>
          <span style={styles.label}>Acumulado</span>
          <strong style={styles.acumulado}>{formatarMoeda(meta.valorAcumulado)}</strong>
        </div>
        <div style={{ textAlign: 'right' }}>
          <span style={styles.label}>Alvo</span>
          <strong style={styles.alvo}>{formatarMoeda(meta.valorAlvo)}</strong>
        </div>
      </div>

      <div style={styles.progressTrack}>
        <div style={{ ...styles.progressFill, width: `${percentual}%` }} />
      </div>

      <div style={styles.pessoasBox}>
        <div style={styles.pessoaLinha}>
          <span style={styles.pessoaLabel}>Dono:</span>
          <span style={styles.donoBadge}>{donoNome}</span>
        </div>

        <div style={styles.pessoaLinha}>
          <span style={styles.pessoaLabel}>
            Participantes ({participantes.length}):
          </span>
          <div style={styles.participantesRow}>
            {participantes.length > 0 ? (
              participantes.map((p, index) => (
                <span
                  key={p.id || p.usuarioId || index}
                  style={styles.partBadge}
                >
                  {p.nome || p.username || p.email || p.usuarioId}
                </span>
              ))
            ) : (
              <span style={styles.semPart}>Apenas o dono</span>
            )}
          </div>
        </div>
      </div>

      <div style={styles.footer}>
        <span style={styles.footerText}>
          {meta.linhasConfirmadas} / {meta.totalLinhas} depósitos
        </span>
        <span style={styles.footerPercent}>{formatarPercentual(percentual)}</span>
      </div>
    </div>
  )
}

const styles = {
  card: {
    backgroundColor: '#1e293b',
    border: '1px solid #334155',
    borderRadius: '12px',
    padding: '1.25rem',
    cursor: 'pointer',
    transition: 'border-color 0.2s, transform 0.15s',
    display: 'flex',
    flexDirection: 'column',
    gap: '1rem',
  },
  top: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'flex-start',
    gap: '0.75rem',
  },
  title: {
    margin: 0,
    color: '#f8fafc',
    fontSize: '1.1rem',
  },
  badge: {
    fontSize: '0.7rem',
    fontWeight: 700,
    padding: '0.2rem 0.55rem',
    borderRadius: '999px',
    letterSpacing: '0.03em',
  },
  badgeAtiva: {
    backgroundColor: 'rgba(16, 185, 129, 0.15)',
    color: '#6ee7b7',
    border: '1px solid rgba(16, 185, 129, 0.4)',
  },
  badgeConcluida: {
    backgroundColor: 'rgba(59, 130, 246, 0.15)',
    color: '#93c5fd',
    border: '1px solid rgba(59, 130, 246, 0.4)',
  },
  badgeCancelada: {
    backgroundColor: 'rgba(239, 68, 68, 0.15)',
    color: '#fca5a5',
    border: '1px solid rgba(239, 68, 68, 0.4)',
  },
  valores: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'flex-end',
  },
  label: {
    display: 'block',
    color: '#94a3b8',
    fontSize: '0.75rem',
    marginBottom: '0.15rem',
  },
  acumulado: {
    color: '#10b981',
    fontSize: '1.2rem',
  },
  alvo: {
    color: '#f8fafc',
    fontSize: '1rem',
  },
  progressTrack: {
    width: '100%',
    height: '8px',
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
  pessoasBox: {
    paddingTop: '0.75rem',
    borderTop: '1px solid #334155',
    display: 'flex',
    flexDirection: 'column',
    gap: '0.45rem',
  },
  pessoaLinha: {
    display: 'flex',
    alignItems: 'center',
    gap: '0.4rem',
    flexWrap: 'wrap',
  },
  pessoaLabel: {
    fontSize: '0.75rem',
    color: '#94a3b8',
  },
  donoBadge: {
    fontSize: '0.75rem',
    fontWeight: 600,
    padding: '0.18rem 0.55rem',
    borderRadius: '999px',
    backgroundColor: 'rgba(16, 185, 129, 0.15)',
    color: '#6ee7b7',
    border: '1px solid rgba(16, 185, 129, 0.35)',
  },
  participantesRow: {
    display: 'flex',
    gap: '0.35rem',
    flexWrap: 'wrap',
  },
  partBadge: {
    fontSize: '0.73rem',
    padding: '0.18rem 0.5rem',
    borderRadius: '999px',
    backgroundColor: '#0f172a',
    color: '#cbd5e1',
    border: '1px solid #334155',
  },
  semPart: {
    fontSize: '0.73rem',
    color: '#64748b',
    fontStyle: 'italic',
  },
  footer: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
    fontSize: '0.82rem',
  },
  footerText: {
    color: '#94a3b8',
  },
  footerPercent: {
    color: '#cbd5e1',
    fontWeight: 600,
  },
}
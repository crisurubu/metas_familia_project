import { formatarMoeda, formatarPercentual } from '../../../shared/utils/formatadores'

const TIPOS_META = {
  PROGRESSIVA: {
    label: 'Progressiva',
    cor: '#38bdf8',
    bg: 'rgba(56, 189, 248, 0.14)',
    borda: 'rgba(56, 189, 248, 0.35)',
  },
  PARCELADA_POR_PRAZO: {
    label: 'Parcelada por Prazo',
    cor: '#fbbf24',
    bg: 'rgba(251, 191, 36, 0.14)',
    borda: 'rgba(251, 191, 36, 0.35)',
  },
  DIVISAO_IGUAL: {
    label: 'Divisão Igual',
    cor: '#c084fc',
    bg: 'rgba(192, 132, 252, 0.14)',
    borda: 'rgba(192, 132, 252, 0.35)',
  },
}

const FREQUENCIAS_LABEL = {
  MENSAL: 'Mensal',
  QUINZENAL: 'Quinzenal',
  SEMANAL: 'Semanal',
}

function formatarDataCurta(dataIso) {
  if (!dataIso) return null
  const [ano, mes, dia] = String(dataIso).split('T')[0].split('-')
  if (!ano || !mes || !dia) return dataIso
  return `${dia}/${mes}/${ano}`
}

export function MetaCard({ meta, onAbrir }) {
  const percentual = Math.min(100, Number(meta.percentualConcluido || 0))
  const participantes = meta.participantes || []
  const donoNome =
    meta.donoNome ||
    meta.donoUsername ||
    meta.dono?.nome ||
    meta.dono?.username ||
    '—'

  const tipoKey = meta.tipoMeta || 'PROGRESSIVA'
  const tipoInfo = TIPOS_META[tipoKey] || TIPOS_META.PROGRESSIVA
  const dataAlvoFormatada = formatarDataCurta(meta.dataAlvo)
  const frequenciaLabel = FREQUENCIAS_LABEL[meta.frequencia] || null
  const ehParcelada = tipoKey === 'PARCELADA_POR_PRAZO'
  const ehDividida = Boolean(meta.valorDivididoPorParticipante) || tipoKey === 'DIVISAO_IGUAL'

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

      <div style={styles.tipoRow}>
        <span
          style={{
            ...styles.tipoBadge,
            color: tipoInfo.cor,
            backgroundColor: tipoInfo.bg,
            border: `1px solid ${tipoInfo.borda}`,
          }}
        >
          {tipoInfo.label}
        </span>

        {ehParcelada && dataAlvoFormatada && (
          <span style={styles.metaInfoChip}>
            Até {dataAlvoFormatada}
          </span>
        )}

        {ehParcelada && frequenciaLabel && (
          <span style={styles.metaInfoChip}>
            {frequenciaLabel}
          </span>
        )}

        {ehDividida && (
          <span style={styles.metaInfoChip}>
            Valor dividido
          </span>
        )}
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
          {meta.linhasConfirmadas} / {meta.totalLinhas}{' '}
          {ehParcelada ? 'parcelas' : tipoKey === 'DIVISAO_IGUAL' ? 'cotas' : 'depósitos'}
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
    gap: '0.85rem',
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
  tipoRow: {
    display: 'flex',
    alignItems: 'center',
    gap: '0.4rem',
    flexWrap: 'wrap',
  },
  tipoBadge: {
    fontSize: '0.7rem',
    fontWeight: 700,
    padding: '0.18rem 0.55rem',
    borderRadius: '999px',
    letterSpacing: '0.02em',
  },
  metaInfoChip: {
    fontSize: '0.7rem',
    fontWeight: 500,
    padding: '0.18rem 0.5rem',
    borderRadius: '999px',
    backgroundColor: '#0f172a',
    color: '#cbd5e1',
    border: '1px solid #334155',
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
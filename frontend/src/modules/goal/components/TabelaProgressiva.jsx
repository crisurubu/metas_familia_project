import { formatarMoeda } from '../../../shared/utils/formatadores'

export function TabelaProgressiva({
  linhas,
  statusMeta,
  processandoNumero,
  onAlternarLinha,
}) {
  const desabilitada = statusMeta === 'CANCELADA'

  return (
    <div style={styles.grid}>
      {linhas.map((linha) => {
        const confirmada = Boolean(linha.confirmada)
        const carregando = processandoNumero === linha.numero

        return (
          <button
            key={linha.id || linha.numero}
            type="button"
            disabled={desabilitada || carregando}
            onClick={() => onAlternarLinha(linha)}
            style={{
              ...styles.celula,
              ...(confirmada ? styles.celulaConfirmada : styles.celulaPendente),
              ...(desabilitada ? styles.celulaDesabilitada : {}),
            }}
            title={
              confirmada
                ? `Linha ${linha.numero} confirmada — clique para desfazer`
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
          </button>
        )
      })}
    </div>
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
}
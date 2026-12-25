import { useCallback, useEffect, useState } from 'react'
import { useAuth } from '../../identity/context/AuthContext'
import { useToast } from '../../../shared/context/ToastContext'
import { metaApi } from '../../goal/api/metaApi'
import { CriarMetaModal } from '../../goal/components/CriarMetaModal'
import { MetaCard } from '../components/MetaCard'

export function DashboardPage({ onSelecionarMeta, onAbrirParceiros }) {
  const { usuario, logout } = useAuth()
  const toast = useToast()

  const [metas, setMetas] = useState([])
  const [carregando, setCarregando] = useState(true)
  const [erro, setErro] = useState('')
  const [modalAberto, setModalAberto] = useState(false)

  const carregarMetas = useCallback(async () => {
    setCarregando(true)
    setErro('')
    try {
      const data = await metaApi.listar()
      setMetas(Array.isArray(data) ? data : [])
    } catch (err) {
      setErro(err.message || 'Erro ao carregar metas.')
    } finally {
      setCarregando(false)
    }
  }, [])

  useEffect(() => {
    carregarMetas()
  }, [carregarMetas])

  function handleMetaCriada(novaMeta) {
    setModalAberto(false)

    const titulo = novaMeta?.titulo ? ` "${novaMeta.titulo}"` : ''
    toast.sucesso(`Meta${titulo} criada com sucesso!`)

    if (novaMeta?.id) {
      onSelecionarMeta(novaMeta.id)
    } else {
      carregarMetas()
    }
  }

  return (
    <div style={styles.page}>
      <header style={styles.header}>
        <div>
          <h1 style={styles.logo}>Metas Família</h1>
          <p style={styles.welcome}>Olá, {usuario?.nome || usuario?.username}</p>
        </div>

        <div style={styles.headerActions}>
          <button type="button" onClick={onAbrirParceiros} style={styles.partnersBtn}>
            Parceiros
          </button>
          <button type="button" onClick={() => setModalAberto(true)} style={styles.newBtn}>
            + Nova Meta
          </button>
          <button type="button" onClick={logout} style={styles.logoutBtn}>
            Sair
          </button>
        </div>
      </header>

      <main style={styles.main}>
        {erro && <div style={styles.erro}>{erro}</div>}

        {carregando ? (
          <p style={styles.estado}>Carregando suas metas...</p>
        ) : metas.length === 0 ? (
          <div style={styles.vazio}>
            <p style={styles.vazioTexto}>Você ainda não possui nenhuma meta cadastrada.</p>
            <button type="button" onClick={() => setModalAberto(true)} style={styles.newBtn}>
              Criar primeira meta
            </button>
          </div>
        ) : (
          <div style={styles.grid}>
            {metas.map((meta) => (
              <MetaCard key={meta.id} meta={meta} onAbrir={onSelecionarMeta} />
            ))}
          </div>
        )}
      </main>

      <CriarMetaModal
        aberto={modalAberto}
        onFechar={() => setModalAberto(false)}
        onCriada={handleMetaCriada}
      />
    </div>
  )
}

const styles = {
  page: {
    minHeight: '100vh',
    backgroundColor: '#0f172a',
    color: '#f8fafc',
    fontFamily: 'system-ui, -apple-system, sans-serif',
  },
  header: {
    maxWidth: '1100px',
    margin: '0 auto',
    padding: '1.5rem 1.25rem',
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
    flexWrap: 'wrap',
    gap: '1rem',
    borderBottom: '1px solid #1e293b',
  },
  logo: {
    margin: 0,
    fontSize: '1.5rem',
    color: '#f8fafc',
  },
  welcome: {
    margin: '0.25rem 0 0',
    fontSize: '0.9rem',
    color: '#94a3b8',
  },
  headerActions: {
    display: 'flex',
    gap: '0.75rem',
    flexWrap: 'wrap',
  },
  partnersBtn: {
    padding: '0.6rem 1rem',
    borderRadius: '8px',
    border: '1px solid #10b981',
    backgroundColor: 'rgba(16, 185, 129, 0.12)',
    color: '#6ee7b7',
    fontWeight: 600,
    fontSize: '0.9rem',
    cursor: 'pointer',
  },
  newBtn: {
    padding: '0.6rem 1.1rem',
    borderRadius: '8px',
    border: 'none',
    backgroundColor: '#10b981',
    color: '#0f172a',
    fontWeight: 700,
    fontSize: '0.9rem',
    cursor: 'pointer',
  },
  logoutBtn: {
    padding: '0.6rem 1rem',
    borderRadius: '8px',
    border: '1px solid #334155',
    backgroundColor: 'transparent',
    color: '#cbd5e1',
    fontWeight: 600,
    fontSize: '0.9rem',
    cursor: 'pointer',
  },
  main: {
    maxWidth: '1100px',
    margin: '0 auto',
    padding: '2rem 1.25rem',
  },
  grid: {
    display: 'grid',
    gridTemplateColumns: 'repeat(auto-fill, minmax(290px, 1fr))',
    gap: '1.25rem',
  },
  estado: {
    color: '#94a3b8',
    textAlign: 'center',
    marginTop: '3rem',
  },
  vazio: {
    backgroundColor: '#1e293b',
    border: '1px dashed #334155',
    borderRadius: '12px',
    padding: '3rem 1.5rem',
    textAlign: 'center',
  },
  vazioTexto: {
    color: '#94a3b8',
    marginBottom: '1.25rem',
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
import { useState } from 'react'
import { ToastProvider } from './shared/context/ToastContext'
import { AuthProvider, useAuth } from './modules/identity/context/AuthContext'
import { AuthPage } from './modules/identity/pages/AuthPage'
import { DashboardPage } from './modules/dash/pages/DashboardPage'
import { MetaDetalhePage } from './modules/goal/pages/MetaDetalhePage'
import { ParceirosPage } from './modules/partnership/pages/ParceirosPage'
import { ConvitePage } from './modules/partnership/pages/ConvitePage'

function extrairTokenConviteDaUrl() {
  const match = window.location.pathname.match(/^\/convite\/([^/]+)\/?$/)
  return match ? match[1] : null
}

function AppContent() {
  const { usuario, carregando } = useAuth()
  const [metaSelecionadaId, setMetaSelecionadaId] = useState(null)
  const [telaParceiros, setTelaParceiros] = useState(false)
  const [conviteToken, setConviteToken] = useState(
    () => extrairTokenConviteDaUrl() || sessionStorage.getItem('convite_token_pendente')
  )
  const [mostrarAuthParaConvite, setMostrarAuthParaConvite] = useState(false)

  function limparUrlConvite() {
    if (window.location.pathname.startsWith('/convite/')) {
      window.history.replaceState({}, '', '/')
    }
    sessionStorage.removeItem('convite_token_pendente')
    setConviteToken(null)
    setMostrarAuthParaConvite(false)
  }

  function handleIrParaAuth() {
    sessionStorage.setItem('convite_token_pendente', conviteToken)
    setMostrarAuthParaConvite(true)
  }

  function handleFinalizarConvite(metaId) {
    limparUrlConvite()
    if (metaId) {
      setMetaSelecionadaId(metaId)
    } else {
      setTelaParceiros(true)
    }
  }

  if (carregando) {
    return (
      <div style={styles.loading}>
        Verificando sessão...
      </div>
    )
  }

  if (conviteToken && (!mostrarAuthParaConvite || usuario)) {
    return (
      <ConvitePage
        token={conviteToken}
        usuario={usuario}
        onIrParaAuth={handleIrParaAuth}
        onFinalizar={handleFinalizarConvite}
      />
    )
  }

  if (!usuario) {
    return <AuthPage />
  }

  if (telaParceiros) {
    return <ParceirosPage onVoltar={() => setTelaParceiros(false)} />
  }

  if (metaSelecionadaId) {
    return (
      <MetaDetalhePage
        metaId={metaSelecionadaId}
        onVoltar={() => setMetaSelecionadaId(null)}
      />
    )
  }

  return (
    <DashboardPage
      onSelecionarMeta={setMetaSelecionadaId}
      onAbrirParceiros={() => setTelaParceiros(true)}
    />
  )
}

export default function App() {
  return (
    <ToastProvider>
      <AuthProvider>
        <AppContent />
      </AuthProvider>
    </ToastProvider>
  )
}

const styles = {
  loading: {
    minHeight: '100vh',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    backgroundColor: '#0f172a',
    color: '#94a3b8',
    fontFamily: 'system-ui, -apple-system, sans-serif',
  },
}
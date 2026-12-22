import { useState } from 'react'
import { AuthProvider, useAuth } from './modules/identity/context/AuthContext'
import { AuthPage } from './modules/identity/pages/AuthPage'
import { DashboardPage } from './modules/dash/pages/DashboardPage'
import { MetaDetalhePage } from './modules/goal/pages/MetaDetalhePage'

function AppContent() {
  const { usuario, carregando } = useAuth()
  const [metaSelecionadaId, setMetaSelecionadaId] = useState(null)

  if (carregando) {
    return (
      <div
        style={{
          minHeight: '100vh',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          backgroundColor: '#0f172a',
          color: '#94a3b8',
          fontFamily: 'system-ui, -apple-system, sans-serif',
        }}
      >
        Verificando sessão...
      </div>
    )
  }

  if (!usuario) {
    return <AuthPage />
  }

  if (metaSelecionadaId) {
    return (
      <MetaDetalhePage
        metaId={metaSelecionadaId}
        onVoltar={() => setMetaSelecionadaId(null)}
      />
    )
  }

  return <DashboardPage onSelecionarMeta={setMetaSelecionadaId} />
}

export default function App() {
  return (
    <AuthProvider>
      <AppContent />
    </AuthProvider>
  )
}
import { useState } from 'react'
import { useAuth } from '../context/AuthContext'
import { useToast } from '../../../shared/context/ToastContext'

export function AuthPage() {
  const { login, cadastro } = useAuth()
  const toast = useToast()

  const [modo, setModo] = useState(() =>
    sessionStorage.getItem('convite_token_pendente') ? 'cadastro' : 'login'
  )
  const [identificador, setIdentificador] = useState('')
  const [senha, setSenha] = useState('')
  const [mostrarSenha, setMostrarSenha] = useState(false)
  const [nome, setNome] = useState('')
  const [username, setUsername] = useState('')
  const [email, setEmail] = useState('')
  const [telefone, setTelefone] = useState('')
  const [erro, setErro] = useState('')
  const [sucesso, setSucesso] = useState('')
  const [enviando, setEnviando] = useState(false)

  async function handleSubmit(event) {
    event.preventDefault()
    setErro('')
    setSucesso('')
    setEnviando(true)

    try {
      if (modo === 'login') {
        await login(identificador.trim(), senha)
      } else {
        await cadastro({
          nome: nome.trim(),
          username: username.trim(),
          email: email.trim(),
          telefone: telefone.trim(),
          senha,
        })
        const mensagemSucesso = 'Cadastro realizado com sucesso! Faça login para continuar.'
        setSucesso(mensagemSucesso)
        toast.sucesso(mensagemSucesso)
        setIdentificador(username.trim() || email.trim())
        setSenha('')
        setMostrarSenha(false)
        setModo('login')
      }
    } catch (err) {
      setErro(err.message || 'Erro ao processar solicitação.')
    } finally {
      setEnviando(false)
    }
  }

  function alternarModo(novoModo) {
    setModo(novoModo)
    setErro('')
    setSucesso('')
    setMostrarSenha(false)
  }

  return (
    <div style={styles.container}>
      <div style={styles.card}>
        <div style={styles.header}>
          <h1 style={styles.title}>Metas Família</h1>
          <p style={styles.subtitle}>
            {modo === 'login'
              ? 'Entre na sua conta para acompanhar suas metas'
              : 'Crie sua conta para começar o desafio'}
          </p>
        </div>

        <div style={styles.tabs}>
          <button
            type="button"
            onClick={() => alternarModo('login')}
            style={{
              ...styles.tab,
              ...(modo === 'login' ? styles.tabAtiva : {}),
            }}
          >
            Entrar
          </button>
          <button
            type="button"
            onClick={() => alternarModo('cadastro')}
            style={{
              ...styles.tab,
              ...(modo === 'cadastro' ? styles.tabAtiva : {}),
            }}
          >
            Cadastrar
          </button>
        </div>

        {erro && <div style={styles.erro}>{erro}</div>}
        {sucesso && <div style={styles.sucesso}>{sucesso}</div>}

        <form onSubmit={handleSubmit} style={styles.form}>
          {modo === 'cadastro' && (
            <>
              <div style={styles.field}>
                <label style={styles.label}>Nome completo</label>
                <input
                  type="text"
                  value={nome}
                  onChange={(e) => setNome(e.target.value)}
                  placeholder="Seu nome"
                  required
                  style={styles.input}
                />
              </div>

              <div style={styles.field}>
                <label style={styles.label}>Usuário (username)</label>
                <input
                  type="text"
                  value={username}
                  onChange={(e) => setUsername(e.target.value)}
                  placeholder="ex: cristiano"
                  required
                  style={styles.input}
                />
              </div>

              <div style={styles.field}>
                <label style={styles.label}>E-mail</label>
                <input
                  type="email"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  placeholder="seu@email.com"
                  required
                  style={styles.input}
                />
              </div>

              <div style={styles.field}>
                <label style={styles.label}>Telefone (WhatsApp)</label>
                <input
                  type="tel"
                  value={telefone}
                  onChange={(e) => setTelefone(e.target.value)}
                  placeholder="ex: (15) 99999-9999"
                  required
                  style={styles.input}
                />
              </div>
            </>
          )}

          {modo === 'login' && (
            <div style={styles.field}>
              <label style={styles.label}>Usuário ou e-mail</label>
              <input
                type="text"
                value={identificador}
                onChange={(e) => setIdentificador(e.target.value)}
                placeholder="ex: admin ou seu@email.com"
                required
                style={styles.input}
              />
            </div>
          )}

          <div style={styles.field}>
            <label style={styles.label}>Senha</label>
            <div style={styles.passwordWrapper}>
              <input
                type={mostrarSenha ? 'text' : 'password'}
                value={senha}
                onChange={(e) => setSenha(e.target.value)}
                placeholder="Digite sua senha"
                required
                style={styles.passwordInput}
              />
              <button
                type="button"
                onClick={() => setMostrarSenha((prev) => !prev)}
                aria-label={mostrarSenha ? 'Ocultar senha' : 'Mostrar senha'}
                title={mostrarSenha ? 'Ocultar senha' : 'Mostrar senha'}
                style={styles.eyeBtn}
              >
                {mostrarSenha ? 'Ocultar' : 'Ver'}
              </button>
            </div>
          </div>

          <button type="submit" disabled={enviando} style={styles.button}>
            {enviando
              ? 'Aguarde...'
              : modo === 'login'
              ? 'Entrar'
              : 'Criar conta'}
          </button>
        </form>
      </div>
    </div>
  )
}

const styles = {
  container: {
    minHeight: '100vh',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    backgroundColor: '#0f172a',
    padding: '1rem',
    fontFamily: 'system-ui, -apple-system, sans-serif',
  },
  card: {
    width: '100%',
    maxWidth: '420px',
    backgroundColor: '#1e293b',
    borderRadius: '12px',
    padding: '2rem',
    border: '1px solid #334155',
    boxShadow: '0 10px 25px rgba(0, 0, 0, 0.35)',
  },
  header: {
    textAlign: 'center',
    marginBottom: '1.5rem',
  },
  title: {
    margin: 0,
    color: '#f8fafc',
    fontSize: '1.75rem',
  },
  subtitle: {
    margin: '0.5rem 0 0',
    color: '#94a3b8',
    fontSize: '0.9rem',
  },
  tabs: {
    display: 'grid',
    gridTemplateColumns: '1fr 1fr',
    gap: '0.5rem',
    backgroundColor: '#0f172a',
    padding: '0.25rem',
    borderRadius: '8px',
    marginBottom: '1.25rem',
  },
  tab: {
    padding: '0.6rem',
    border: 'none',
    borderRadius: '6px',
    backgroundColor: 'transparent',
    color: '#94a3b8',
    cursor: 'pointer',
    fontWeight: 600,
    fontSize: '0.9rem',
  },
  tabAtiva: {
    backgroundColor: '#334155',
    color: '#f8fafc',
  },
  form: {
    display: 'flex',
    flexDirection: 'column',
    gap: '1rem',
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
  passwordWrapper: {
    position: 'relative',
    display: 'flex',
    alignItems: 'center',
  },
  passwordInput: {
    width: '100%',
    padding: '0.7rem 4.2rem 0.7rem 0.85rem',
    borderRadius: '8px',
    border: '1px solid #475569',
    backgroundColor: '#0f172a',
    color: '#f8fafc',
    fontSize: '0.95rem',
    outline: 'none',
  },
  eyeBtn: {
    position: 'absolute',
    right: '0.65rem',
    background: 'transparent',
    border: 'none',
    color: '#94a3b8',
    fontSize: '0.8rem',
    fontWeight: 600,
    cursor: 'pointer',
    padding: '0.2rem 0.35rem',
  },
  button: {
    marginTop: '0.5rem',
    padding: '0.8rem',
    borderRadius: '8px',
    border: 'none',
    backgroundColor: '#10b981',
    color: '#0f172a',
    fontWeight: 700,
    fontSize: '0.95rem',
    cursor: 'pointer',
  },
  erro: {
    padding: '0.7rem 0.85rem',
    borderRadius: '8px',
    backgroundColor: 'rgba(239, 68, 68, 0.15)',
    border: '1px solid #ef4444',
    color: '#fca5a5',
    fontSize: '0.85rem',
    marginBottom: '1rem',
  },
  sucesso: {
    padding: '0.7rem 0.85rem',
    borderRadius: '8px',
    backgroundColor: 'rgba(16, 185, 129, 0.15)',
    border: '1px solid #10b981',
    color: '#6ee7b7',
    fontSize: '0.85rem',
    marginBottom: '1rem',
  },
}
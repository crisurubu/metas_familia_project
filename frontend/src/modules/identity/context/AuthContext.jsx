import { createContext, useContext, useEffect, useState } from 'react'
import { authApi } from '../api/authApi'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [usuario, setUsuario] = useState(null)
  const [carregando, setCarregando] = useState(true)

  useEffect(() => {
    async function carregarSessao() {
      try {
        const data = await authApi.me()
        setUsuario(data)
      } catch {
        setUsuario(null)
      } finally {
        setCarregando(false)
      }
    }

    carregarSessao()
  }, [])

  async function login(identificador, senha) {
    const data = await authApi.login({ identificador, senha })
    setUsuario(data)
    return data
  }

  async function cadastro({ nome, username, email, telefone, senha }) {
    const data = await authApi.cadastro({ nome, username, email, telefone, senha })
    return data
  }

  async function logout() {
    try {
      await authApi.logout()
    } finally {
      setUsuario(null)
    }
  }

  return (
    <AuthContext.Provider value={{ usuario, carregando, login, cadastro, logout }}>
      {children}
    </AuthContext.Provider>
  )
}

export function useAuth() {
  const context = useContext(AuthContext)
  if (!context) {
    throw new Error('useAuth deve ser utilizado dentro de um AuthProvider.')
  }
  return context
}
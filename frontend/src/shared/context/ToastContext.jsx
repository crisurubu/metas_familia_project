import { createContext, useCallback, useContext, useEffect, useState } from 'react'
import { ToastContainer } from '../components/Toast'

const ToastContext = createContext(null)

let globalNotify = null

export function notificarGlobal(tipo, mensagem, titulo) {
  if (globalNotify) {
    globalNotify(tipo, mensagem, titulo)
  }
}

export function ToastProvider({ children }) {
  const [toasts, setToasts] = useState([])

  const remover = useCallback((id) => {
    setToasts((prev) => prev.filter((t) => t.id !== id))
  }, [])

  const adicionar = useCallback(
    (tipo, mensagem, titulo) => {
      const id = `${Date.now()}-${Math.random().toString(36).slice(2, 8)}`
      setToasts((prev) => [...prev.slice(-3), { id, tipo, mensagem, titulo }])

      setTimeout(() => {
        remover(id)
      }, 4500)
    },
    [remover]
  )

  useEffect(() => {
    globalNotify = adicionar
    return () => {
      globalNotify = null
    }
  }, [adicionar])

  const value = {
    sucesso: (msg, titulo) => adicionar('sucesso', msg, titulo),
    aviso: (msg, titulo) => adicionar('aviso', msg, titulo),
    erro: (msg, titulo) => adicionar('erro', msg, titulo),
  }

  return (
    <ToastContext.Provider value={value}>
      {children}
      <ToastContainer toasts={toasts} onClose={remover} />
    </ToastContext.Provider>
  )
}

export function useToast() {
  const context = useContext(ToastContext)
  if (!context) {
    throw new Error('useToast deve ser usado dentro de <ToastProvider>.')
  }
  return context
}
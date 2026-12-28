import { useCallback, useMemo, useRef, useState, type ReactNode } from 'react'

import { ContextoToast, type TipoToast } from './contextoToast'
import { Toast } from './Toast'

import styles from './Toast.module.css'

interface ToastEmExibicao {
  id: number
  mensagem: string
  tipo: TipoToast
  saindo: boolean
}

const duracaoMs: Record<TipoToast, number> = {
  sucesso: 3000,
  remocao: 3000,
  erro: 4500,
}

/** Mesmo tempo da animação de saída em Toast.module.css. */
const duracaoSaidaMs = 340

export function ToastProvider({ children }: { children: ReactNode }) {
  const [toasts, setToasts] = useState<ToastEmExibicao[]>([])
  const proximoId = useRef(0)

  const remover = useCallback((id: number) => {
    setToasts((atuais) => atuais.map((toast) => (toast.id === id ? { ...toast, saindo: true } : toast)))
    window.setTimeout(() => {
      setToasts((atuais) => atuais.filter((toast) => toast.id !== id))
    }, duracaoSaidaMs)
  }, [])

  const mostrar = useCallback(
    (mensagem: string, tipo: TipoToast = 'sucesso') => {
      proximoId.current += 1
      const id = proximoId.current
      setToasts((atuais) => [...atuais, { id, mensagem, tipo, saindo: false }])
      window.setTimeout(() => remover(id), duracaoMs[tipo])
    },
    [remover],
  )

  const contexto = useMemo(() => ({ mostrar }), [mostrar])

  return (
    <ContextoToast.Provider value={contexto}>
      {children}
      <div className={styles.regiao} aria-live="polite">
        {toasts.map((toast) => (
          <Toast
            key={toast.id}
            mensagem={toast.mensagem}
            tipo={toast.tipo}
            saindo={toast.saindo}
            onFechar={() => remover(toast.id)}
          />
        ))}
      </div>
    </ContextoToast.Provider>
  )
}

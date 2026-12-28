import { useCallback, useMemo, useRef, useState, type ReactNode } from 'react'

import { ContextoToast, type TipoToast } from './contextoToast'
import { Toast } from './Toast'

import styles from './Toast.module.css'

interface ToastEmExibicao {
  id: number
  mensagem: string
  tipo: TipoToast
}

const duracaoMs: Record<TipoToast, number> = {
  sucesso: 3000,
  remocao: 3000,
  erro: 4500,
}

export function ToastProvider({ children }: { children: ReactNode }) {
  const [toasts, setToasts] = useState<ToastEmExibicao[]>([])
  const proximoId = useRef(0)

  const remover = useCallback((id: number) => {
    setToasts((atuais) => atuais.filter((toast) => toast.id !== id))
  }, [])

  const mostrar = useCallback(
    (mensagem: string, tipo: TipoToast = 'sucesso') => {
      proximoId.current += 1
      const id = proximoId.current
      setToasts((atuais) => [...atuais, { id, mensagem, tipo }])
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
          <Toast key={toast.id} mensagem={toast.mensagem} tipo={toast.tipo} onFechar={() => remover(toast.id)} />
        ))}
      </div>
    </ContextoToast.Provider>
  )
}

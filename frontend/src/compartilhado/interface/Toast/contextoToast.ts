import { createContext, useContext } from 'react'

export type TipoToast = 'sucesso' | 'erro' | 'remocao'

export interface FuncoesToast {
  mostrar: (mensagem: string, tipo?: TipoToast) => void
}

export const ContextoToast = createContext<FuncoesToast | null>(null)

/** Mostra uma mensagem temporária no canto superior direito. Precisa estar dentro de `ToastProvider`. */
export function useToast(): FuncoesToast {
  const contexto = useContext(ContextoToast)
  if (!contexto) throw new Error('useToast precisa estar dentro de ToastProvider.')
  return contexto
}

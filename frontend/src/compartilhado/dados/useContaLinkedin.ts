import { useEffect, useState } from 'react'

import { buscarContaLinkedin, type ContaLinkedin } from './conexoes'

export interface EstadoContaLinkedin {
  carregando: boolean
  erro: boolean
  conta: ContaLinkedin | null
}

/** Carrega a conta do LinkedIn conectada. Busca de novo quando `chave` muda. */
export function useContaLinkedin(chave?: string): EstadoContaLinkedin {
  const [estado, setEstado] = useState<EstadoContaLinkedin>({ carregando: true, erro: false, conta: null })

  useEffect(() => {
    let cancelado = false
    buscarContaLinkedin()
      .then((conta) => {
        if (!cancelado) setEstado({ carregando: false, erro: false, conta })
      })
      .catch(() => {
        if (!cancelado) setEstado({ carregando: false, erro: true, conta: null })
      })
    return () => {
      cancelado = true
    }
  }, [chave])

  return estado
}

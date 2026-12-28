import { useEffect, useState } from 'react'

import { buscarPublicacoes, type Publicacao } from './publicacoes'

export interface EstadoPublicacoes {
  carregando: boolean
  erro: boolean
  publicacoes: Publicacao[]
}

/** Carrega as publicações do usuário. */
export function usePublicacoes(): EstadoPublicacoes {
  const [estado, setEstado] = useState<EstadoPublicacoes>({ carregando: true, erro: false, publicacoes: [] })

  useEffect(() => {
    let cancelado = false
    buscarPublicacoes()
      .then((publicacoes) => {
        if (!cancelado) setEstado({ carregando: false, erro: false, publicacoes })
      })
      .catch(() => {
        if (!cancelado) setEstado({ carregando: false, erro: true, publicacoes: [] })
      })
    return () => {
      cancelado = true
    }
  }, [])

  return estado
}

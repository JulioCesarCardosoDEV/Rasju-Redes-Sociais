import { useCallback, useEffect, useState } from 'react'

import { buscarPublicacoes, type Publicacao } from './publicacoes'

export interface EstadoPublicacoes {
  carregando: boolean
  erro: boolean
  publicacoes: Publicacao[]
  recarregar: () => void
}

/** Carrega as publicações do usuário. `recarregar` busca de novo, por exemplo depois de cadastrar uma. */
export function usePublicacoes(): EstadoPublicacoes {
  const [estado, setEstado] = useState({ carregando: true, erro: false, publicacoes: [] as Publicacao[] })
  const [versao, setVersao] = useState(0)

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
  }, [versao])

  const recarregar = useCallback(() => {
    setEstado((atual) => ({ ...atual, carregando: true }))
    setVersao((v) => v + 1)
  }, [])

  return { ...estado, recarregar }
}

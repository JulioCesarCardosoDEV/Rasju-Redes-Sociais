import { useCallback, useEffect, useState } from 'react'

import { buscarVagas, type Vaga } from './vagas'

export interface EstadoVagas {
  carregando: boolean
  erro: boolean
  vagas: Vaga[]
  recarregar: () => void
}

/** Carrega as vagas guardadas do usuário. `recarregar` busca de novo, por exemplo depois de uma nova busca. */
export function useVagas(): EstadoVagas {
  const [estado, setEstado] = useState({ carregando: true, erro: false, vagas: [] as Vaga[] })
  const [versao, setVersao] = useState(0)

  useEffect(() => {
    let cancelado = false
    buscarVagas()
      .then((vagas) => {
        if (!cancelado) setEstado({ carregando: false, erro: false, vagas })
      })
      .catch(() => {
        if (!cancelado) setEstado({ carregando: false, erro: true, vagas: [] })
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

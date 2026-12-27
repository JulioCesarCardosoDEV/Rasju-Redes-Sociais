import { useEffect, useState } from 'react'

import { buscarPerfilLinkedin, type PerfilLinkedin } from './conexoes'

export interface EstadoPerfilLinkedin {
  carregando: boolean
  erro: boolean
  perfil: PerfilLinkedin | null
}

/** Carrega o resumo do perfil do LinkedIn. */
export function usePerfilLinkedin(): EstadoPerfilLinkedin {
  const [estado, setEstado] = useState<EstadoPerfilLinkedin>({ carregando: true, erro: false, perfil: null })

  useEffect(() => {
    let cancelado = false
    buscarPerfilLinkedin()
      .then((perfil) => {
        if (!cancelado) setEstado({ carregando: false, erro: false, perfil })
      })
      .catch(() => {
        if (!cancelado) setEstado({ carregando: false, erro: true, perfil: null })
      })
    return () => {
      cancelado = true
    }
  }, [])

  return estado
}

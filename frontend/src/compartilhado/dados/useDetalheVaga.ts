import { useEffect, useState } from 'react'

import { buscarDetalheVaga, type VagaDetalhada } from './vagas'

export interface EstadoDetalheVaga {
  carregando: boolean
  erro: string | null
  vaga: VagaDetalhada | null
}

/** Carrega a vaga com os detalhes. A primeira abertura consulta a fonte externa. */
export function useDetalheVaga(jobId: string): EstadoDetalheVaga {
  const [estado, setEstado] = useState<EstadoDetalheVaga>({ carregando: true, erro: null, vaga: null })

  useEffect(() => {
    let cancelado = false
    buscarDetalheVaga(jobId)
      .then((vaga) => {
        if (!cancelado) setEstado({ carregando: false, erro: null, vaga })
      })
      .catch((falha: unknown) => {
        if (!cancelado) {
          setEstado({
            carregando: false,
            erro: falha instanceof Error ? falha.message : 'Não foi possível carregar a vaga.',
            vaga: null,
          })
        }
      })
    return () => {
      cancelado = true
    }
  }, [jobId])

  return estado
}

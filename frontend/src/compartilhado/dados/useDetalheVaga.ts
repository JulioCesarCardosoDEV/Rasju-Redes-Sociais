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
    const controle = new AbortController()
    buscarDetalheVaga(jobId, controle.signal)
      .then((vaga) => {
        if (!controle.signal.aborted) setEstado({ carregando: false, erro: null, vaga })
      })
      .catch((falha: unknown) => {
        if (!controle.signal.aborted) {
          setEstado({
            carregando: false,
            erro: falha instanceof Error ? falha.message : 'Não foi possível carregar a vaga.',
            vaga: null,
          })
        }
      })
    return () => {
      controle.abort()
    }
  }, [jobId])

  return estado
}

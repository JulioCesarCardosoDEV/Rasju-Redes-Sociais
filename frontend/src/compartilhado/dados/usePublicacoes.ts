import { buscarPublicacoes, type Publicacao } from './publicacoes'
import { useConsulta } from './useConsulta'

const SEM_PUBLICACOES: Publicacao[] = []

export interface EstadoPublicacoes {
  carregando: boolean
  erro: boolean
  publicacoes: Publicacao[]
  recarregar: () => void
}

/** Publicações do usuário. `recarregar` atualiza a lista, por exemplo depois de cadastrar uma. */
export function usePublicacoes(): EstadoPublicacoes {
  const { dados, carregando, erro, recarregar } = useConsulta('publicacoes', buscarPublicacoes)
  return { carregando, erro, publicacoes: dados ?? SEM_PUBLICACOES, recarregar }
}

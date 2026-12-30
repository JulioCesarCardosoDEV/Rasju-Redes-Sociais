import { useConsulta } from './useConsulta'
import { buscarVagas, type Vaga } from './vagas'

export interface EstadoVagas {
  carregando: boolean
  erro: boolean
  vagas: Vaga[]
  recarregar: () => void
}

/** Vagas guardadas do usuário. `recarregar` atualiza a lista, por exemplo depois de uma nova busca. */
export function useVagas(): EstadoVagas {
  const { dados, carregando, erro, recarregar } = useConsulta('vagas', buscarVagas)
  return { carregando, erro, vagas: dados ?? [], recarregar }
}

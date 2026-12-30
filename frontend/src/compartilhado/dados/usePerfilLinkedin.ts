import { buscarPerfilLinkedin, type PerfilLinkedin } from './conexoes'
import { useConsulta } from './useConsulta'

export interface EstadoPerfilLinkedin {
  carregando: boolean
  erro: boolean
  perfil: PerfilLinkedin | null
}

/** Resumo do perfil do LinkedIn. */
export function usePerfilLinkedin(): EstadoPerfilLinkedin {
  const { dados, carregando, erro } = useConsulta('perfil-linkedin', buscarPerfilLinkedin)
  return { carregando, erro, perfil: dados ?? null }
}

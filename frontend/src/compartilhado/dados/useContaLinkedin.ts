import { buscarContaLinkedin, type ContaLinkedin } from './conexoes'
import { useConsulta } from './useConsulta'

export interface EstadoContaLinkedin {
  carregando: boolean
  erro: boolean
  conta: ContaLinkedin | null
}

/** Conta do LinkedIn conectada. Busca de novo quando `chave` muda. */
export function useContaLinkedin(chave?: string): EstadoContaLinkedin {
  const { dados, carregando, erro } = useConsulta('conta-linkedin', buscarContaLinkedin, chave)
  return { carregando, erro, conta: dados ?? null }
}

import { buscarEmpresas, type Empresa } from './empresas'
import { useConsulta } from './useConsulta'

const SEM_EMPRESAS: Empresa[] = []

/** Empresas das vagas guardadas do usuário. */
export function useEmpresas() {
  const { dados, carregando, erro } = useConsulta('empresas', buscarEmpresas)
  return { carregando, erro, empresas: dados ?? SEM_EMPRESAS }
}

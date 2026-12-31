export interface Empresa {
  nome: string
  vagas: number
  /** Logo, endereço e setores são conhecidos depois que alguma vaga da empresa é aberta */
  urlLogo: string | null
  urlEmpresa: string | null
  setores: string | null
}

export async function buscarEmpresas(): Promise<Empresa[]> {
  const resposta = await fetch('/api/empresas')
  if (!resposta.ok) throw new Error(`Falha ao consultar as empresas: ${resposta.status}`)
  return resposta.json()
}

/** Dados da conta do LinkedIn */
export interface ContaLinkedin {
  nome: string
  email: string
  urlFoto: string | null
  conectadaEm: string
}

/** Busca a conta conectada. Devolve null se não houver conexão. */
export async function buscarContaLinkedin(): Promise<ContaLinkedin | null> {
  const resposta = await fetch('/linkedin/conta')
  if (resposta.status === 404) return null
  if (!resposta.ok) throw new Error(`Falha ao consultar a conexão: ${resposta.status}`)
  return resposta.json()
}

type Data = string | null

export interface PerfilLinkedin {
  titulo: string | null
  local: string | null
  experiencias: { cargo: string; empresa: string | null; local: string | null; modalidade: string | null; inicio: Data; fim: Data; atual: boolean }[]
  formacoes: { instituicao: string; curso: string | null; grau: string | null; inicio: Data; fim: Data }[]
  certificacoes: { nome: string; emissor: string | null; emitidaEm: Data; url: string | null }[]
  habilidades: string[]
  idiomas: { idioma: string; nivel: string | null }[]
  projetos: { nome: string; descricao: string | null; inicio: Data; fim: Data }[]
}

/** Busca o resumo do perfil. Devolve null se não houver conexão. */
export async function buscarPerfilLinkedin(): Promise<PerfilLinkedin | null> {
  const resposta = await fetch('/linkedin/perfil')
  if (resposta.status === 404) return null
  if (!resposta.ok) throw new Error(`Falha ao consultar o perfil: ${resposta.status}`)
  return resposta.json()
}

/** Desconecta a conta do LinkedIn */
export async function desconectarLinkedin(): Promise<void> {
  const resposta = await fetch('/linkedin/conta', { method: 'DELETE' })
  if (!resposta.ok) throw new Error(`Falha ao desconectar: ${resposta.status}`)
}

/** Começa a conexão */
export function conectarLinkedin() {
  window.location.href = '/linkedin/conectar'
}

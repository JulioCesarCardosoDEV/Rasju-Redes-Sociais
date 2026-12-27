/** Dados da conta do LinkedIn */
export interface ContaLinkedin {
  nome: string
  email: string
  conectadaEm: string
}

/**
 * Busca a conta conectada.
 * Devolve null quando o usuário ainda não conectou (o backend responde 404).
 */
export async function buscarContaLinkedin(): Promise<ContaLinkedin | null> {
  const resposta = await fetch('/linkedin/conta')
  if (resposta.status === 404) return null
  if (!resposta.ok) throw new Error(`Falha ao consultar a conexão: ${resposta.status}`)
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

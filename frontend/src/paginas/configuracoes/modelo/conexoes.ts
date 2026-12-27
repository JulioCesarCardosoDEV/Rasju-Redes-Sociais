/** Dados da conta do LinkedIn, como o backend devolve em GET /linkedin/conta. */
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

/** Começa a conexão: o backend redireciona para a tela de autorização do LinkedIn. */
export function conectarLinkedin() {
  window.location.href = '/linkedin/conectar'
}

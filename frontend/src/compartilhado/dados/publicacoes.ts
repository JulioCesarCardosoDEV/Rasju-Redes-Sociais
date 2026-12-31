export interface Publicacao {
  id: number
  rede: 'LINKEDIN'
  tipo: 'PROPRIA' | 'COMPARTILHADA'
  assunto: string | null
  /** Texto vindo da rede, ex.: "há 1 ano" */
  publicadoEmRelativo: string | null
  /** Métricas: null quando a rede não informou o valor */
  curtidas: number | null
  comentarios: number | null
  compartilhamentos: number | null
  impressoes: number | null
  temImagem: boolean
  /** Link da publicação na rede. Nulo quando não foi cadastrado. */
  url: string | null
  /** Identificador da publicação na rede. Nulo quando não há vínculo com o LinkedIn. */
  urnRede: string | null
  /** LINKEDIN: veio ou está no LinkedIn. SISTEMA: cadastrada só no Rasju. */
  origem: 'LINKEDIN' | 'SISTEMA'
}

/**
 * Onde a publicação está ou para onde ela deve ir:
 * SOMENTE_SISTEMA: só no Rasju; JA_NO_LINKEDIN: já existe no LinkedIn (informa o link);
 * PUBLICAR_NO_LINKEDIN: o Rasju publica no LinkedIn e guarda o link.
 */
export type DestinoPublicacao = 'SOMENTE_SISTEMA' | 'JA_NO_LINKEDIN' | 'PUBLICAR_NO_LINKEDIN'

export interface NovaPublicacaoDados {
  tipo: Publicacao['tipo']
  assunto: string
  url: string
  imagem: File | null
  destino: DestinoPublicacao
}

/** Endereço da imagem. Só existe quando `temImagem` é verdadeiro. */
export function urlImagemPublicacao(id: number): string {
  return `/api/publicacoes/${id}/imagem`
}

/** Busca as publicações salvas no banco. */
export async function buscarPublicacoes(filtros = '', sinal?: AbortSignal): Promise<Publicacao[]> {
  const resposta = await fetch(`/api/publicacoes?${filtros}`, { signal: sinal })
  if (!resposta.ok) throw new Error(`Falha ao consultar as publicações: ${resposta.status}`)
  return resposta.json()
}

/** Diz se o usuário pode publicar direto no LinkedIn agora. */
export async function buscarPublicarNoLinkedinDisponivel(): Promise<boolean> {
  const resposta = await fetch('/api/publicacoes/destinos')
  if (!resposta.ok) return false
  const corpo = await resposta.json()
  return corpo.publicarNoLinkedin === true
}

/** Cadastra uma publicação. Lança erro com a mensagem do servidor quando os dados não forem aceitos. */
export async function cadastrarPublicacao(dados: NovaPublicacaoDados): Promise<void> {
  const corpo = new FormData()
  corpo.append('tipo', dados.tipo)
  corpo.append('assunto', dados.assunto)
  corpo.append('destino', dados.destino)
  if (dados.url) corpo.append('url', dados.url)
  if (dados.imagem) corpo.append('imagem', dados.imagem)

  const resposta = await fetch('/api/publicacoes', { method: 'POST', body: corpo })
  if (resposta.ok) return

  const erro = await resposta.json().catch(() => null)
  throw new Error(erro?.erro ?? `Não foi possível cadastrar a publicação (${resposta.status}).`)
}

/** Altera o texto e o link salvos no sistema. Não altera o post no LinkedIn. Lança erro com a mensagem do servidor. */
export async function atualizarPublicacao(id: number, dados: { assunto: string; url: string }): Promise<void> {
  const resposta = await fetch(`/api/publicacoes/${id}`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ assunto: dados.assunto, url: dados.url || null }),
  })
  if (resposta.ok) return

  const erro = await resposta.json().catch(() => null)
  throw new Error(erro?.erro ?? `Não foi possível salvar a publicação (${resposta.status}).`)
}

/** Remove a publicação do sistema e, se ela estiver vinculada, do LinkedIn. Lança erro com a mensagem do servidor. */
export async function excluirPublicacao(id: number): Promise<void> {
  const resposta = await fetch(`/api/publicacoes/${id}`, { method: 'DELETE' })
  if (resposta.ok) return

  const erro = await resposta.json().catch(() => null)
  throw new Error(erro?.erro ?? `Não foi possível remover a publicação (${resposta.status}).`)
}

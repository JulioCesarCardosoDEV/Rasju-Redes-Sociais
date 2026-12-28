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
}

/** Endereço da imagem. Só existe quando `temImagem` é verdadeiro. */
export function urlImagemPublicacao(id: number): string {
  return `/api/publicacoes/${id}/imagem`
}

/** Busca as publicações salvas no banco. */
export async function buscarPublicacoes(): Promise<Publicacao[]> {
  const resposta = await fetch('/api/publicacoes')
  if (!resposta.ok) throw new Error(`Falha ao consultar as publicações: ${resposta.status}`)
  return resposta.json()
}

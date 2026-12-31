export interface Vaga {
  jobId: string
  titulo: string
  empresa: string
  localizacao: string | null
  /** Data no formato AAAA-MM-DD, ou nula quando a fonte não informou */
  publicadaEm: string | null
  link: string | null
  termoBusca: string
  /** Conhecido depois que alguma vaga da empresa é aberta */
  urlLogo: string | null
}

export async function buscarVagas(filtros = '', sinal?: AbortSignal): Promise<Vaga[]> {
  const resposta = await fetch(`/api/vagas?${filtros}`, { signal: sinal })
  if (!resposta.ok) throw new Error(`Falha ao consultar as vagas: ${resposta.status}`)
  return resposta.json()
}

/** Busca vagas na fonte externa e guarda as novas. Devolve as encontradas nesta busca. Lança erro com a mensagem do servidor. */
export async function buscarNovasVagas(termo: string, localizacao: string): Promise<Vaga[]> {
  const resposta = await fetch('/api/vagas/busca', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ termo, localizacao: localizacao || null }),
  })
  if (resposta.ok) return resposta.json()

  const erro = await resposta.json().catch(() => null)
  throw new Error(erro?.erro ?? `Não foi possível buscar vagas (${resposta.status}).`)
}

/** Detalhes da vaga, buscados na fonte quando a vaga é aberta pela primeira vez. */
export interface DetalheVaga {
  descricao: string | null
  senioridade: string | null
  tipoContrato: string | null
  setores: string | null
  candidaturas: string | null
  salario: string | null
  urlLogo: string | null
  urlEmpresa: string | null
}

export interface VagaDetalhada {
  vaga: Vaga
  /** Nulo enquanto os detalhes ainda não foram buscados */
  detalhe: DetalheVaga | null
}

export async function buscarDetalheVaga(jobId: string, sinal?: AbortSignal): Promise<VagaDetalhada> {
  const resposta = await fetch(`/api/vagas/${encodeURIComponent(jobId)}`, { signal: sinal })
  if (resposta.ok) return resposta.json()

  const erro = await resposta.json().catch(() => null)
  throw new Error(erro?.erro ?? `Não foi possível carregar a vaga (${resposta.status}).`)
}

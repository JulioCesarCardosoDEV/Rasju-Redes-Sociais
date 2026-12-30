export type BlocoDescricao = { tipo: 'paragrafo'; texto: string } | { tipo: 'lista'; itens: string[] }

export interface SecaoDescricao {
  titulo: string | null
  blocos: BlocoDescricao[]
}

/** Título de seção: começa depois de um fim de frase (ou de ";"), tem até ~90 caracteres e termina com ":". */
const REGEX_TITULO = /(^|[.!?;]\s+)([A-ZÀ-Ú][^.!?;:]{2,90}):\s/g

const REGEX_INICIO_EMOJI = /^\p{Extended_Pictographic}/u

function paragrafoOuVazio(texto: string): BlocoDescricao[] {
  const limpo = texto.trim().replace(/[;\s]+$/, '')
  return limpo ? [{ tipo: 'paragrafo', texto: limpo }] : []
}

/** Separa o conteúdo de uma seção em parágrafos e listas, quando a fonte deixou pistas de lista. */
function blocosDoConteudo(conteudo: string): BlocoDescricao[] {
  const partes = conteudo
    .split(/(?=\p{Extended_Pictographic})/u)
    .map((parte) => parte.trim())
    .filter(Boolean)
  const itensComEmoji = partes.filter((parte) => REGEX_INICIO_EMOJI.test(parte))

  if (itensComEmoji.length >= 2) {
    const antes = partes.filter((parte) => !REGEX_INICIO_EMOJI.test(parte)).join(' ')
    return [...paragrafoOuVazio(antes), { tipo: 'lista', itens: itensComEmoji }]
  }

  const itens = conteudo
    .split(/;\s+/)
    .map((item) => item.trim().replace(/;$/, ''))
    .filter(Boolean)
  if (itens.length >= 3) {
    return [{ tipo: 'lista', itens }]
  }

  return paragrafoOuVazio(conteudo)
}

/**
 * Organiza a descrição de uma vaga em seções. A fonte entrega tudo num texto só, sem quebras de linha,
 * então os títulos e as listas são reconhecidos pelo formato usual das vagas.
 */
export function formatarDescricao(texto: string): SecaoDescricao[] {
  const limpo = texto.replace(/\s+/g, ' ').trim()
  const titulos = [...limpo.matchAll(REGEX_TITULO)].map((m) => {
    const inicioTitulo = (m.index ?? 0) + m[1].length
    return { titulo: m[2].trim(), inicioTitulo, inicioConteudo: inicioTitulo + m[2].length + 2 }
  })

  const secoes: SecaoDescricao[] = []
  const preambulo = titulos.length ? limpo.slice(0, titulos[0].inicioTitulo) : limpo
  if (preambulo.trim()) {
    secoes.push({ titulo: null, blocos: blocosDoConteudo(preambulo) })
  }

  titulos.forEach((t, indice) => {
    const fim = indice + 1 < titulos.length ? titulos[indice + 1].inicioTitulo : limpo.length
    const conteudo = limpo.slice(t.inicioConteudo, fim)
    secoes.push({ titulo: t.titulo, blocos: blocosDoConteudo(conteudo) })
  })

  return secoes
}

export interface Atalho {
  letra: string
  teclas: string
  descricao: string
}

export const ATALHOS = {
  acaoPrincipal: {
    letra: 'n',
    teclas: 'Alt + N',
    descricao: 'Abre “Nova publicação” em Publicações e “Buscar vagas” em Vagas',
  },
  pesquisar: {
    letra: 'p',
    teclas: 'Alt + P',
    descricao: 'Vai para o campo de pesquisa em Publicações e em Vagas',
  },
} satisfies Record<string, Atalho>

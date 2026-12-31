/** Caminhos de todas as telas do sistema. Use sempre estas constantes, nunca strings soltas. */
export const ROTAS = {
  visaoGeral: '/visao-geral',
  desempenho: '/desempenho',
  publicacoes: '/publicacoes',
  vagas: '/vagas',
  vagaDetalhe: '/vagas/:jobId',
  empresas: '/empresas',
  empresaDetalhe: '/empresas/:nome',
  calendario: '/calendario',
  contatos: '/contatos',
  configuracoes: '/configuracoes',
  perfil: '/perfil',
  documentacao: '/documentacao',
} as const

/** TODO: trocar pela URL real da central de ajuda. */
export const URL_CENTRAL_AJUDA = '#'

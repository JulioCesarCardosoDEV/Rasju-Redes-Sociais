import { CabecalhoPagina } from '../CabecalhoPagina/CabecalhoPagina'

interface PagePlaceholderProps {
  title: string
}

export function PlaceholderPagina({ title }: PagePlaceholderProps) {
  return <CabecalhoPagina titulo={title} subtitulo="Esta tela ainda será construída." />
}

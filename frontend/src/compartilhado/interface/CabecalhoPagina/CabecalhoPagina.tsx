import type { ReactNode } from 'react'

import styles from './CabecalhoPagina.module.css'

interface CabecalhoPaginaProps {
  titulo: string
  subtitulo?: ReactNode
  acao?: ReactNode
  /** Linha extra dentro do painel, como a busca e os filtros */
  children?: ReactNode
}

export function CabecalhoPagina({ titulo, subtitulo, acao, children }: CabecalhoPaginaProps) {
  return (
    <div className={styles.root}>
      <div className={styles.textos}>
        <h1 className={styles.titulo}>{titulo}</h1>
        {subtitulo && <p className={styles.subtitulo}>{subtitulo}</p>}
      </div>
      {acao}
      {children && <div className={styles.extra}>{children}</div>}
    </div>
  )
}

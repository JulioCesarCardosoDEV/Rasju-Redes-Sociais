import type { ReactNode } from 'react'

import styles from './CabecalhoPagina.module.css'

interface CabecalhoPaginaProps {
  titulo: string
  subtitulo?: ReactNode
  acao?: ReactNode
}

export function CabecalhoPagina({ titulo, subtitulo, acao }: CabecalhoPaginaProps) {
  return (
    <div className={styles.root}>
      <div className={styles.textos}>
        <h1 className={styles.titulo}>{titulo}</h1>
        {subtitulo && <p className={styles.subtitulo}>{subtitulo}</p>}
      </div>
      {acao}
    </div>
  )
}

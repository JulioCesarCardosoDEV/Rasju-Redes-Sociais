import { useState } from 'react'

import styles from './Avatar.module.css'

interface AvatarProps {
  initials: string
  /** "workspace": quadrado arredondado. "user": círculo. */
  variant?: 'workspace' | 'user'
  /** Sem foto, ou se ela falhar, mostra as iniciais. */
  imagemUrl?: string | null
  tamanho?: 'padrao' | 'grande'
}

export function Avatar({ initials, variant = 'user', imagemUrl, tamanho = 'padrao' }: AvatarProps) {
  const [urlComFalha, setUrlComFalha] = useState<string | null>(null)
  const classes = `${styles.avatar} ${styles[variant]} ${tamanho === 'grande' ? styles.grande : ''}`

  if (imagemUrl && imagemUrl !== urlComFalha) {
    return (
      <img
        className={`${classes} ${styles.imagem}`}
        src={imagemUrl}
        alt=""
        aria-hidden="true"
        referrerPolicy="no-referrer"
        onError={() => setUrlComFalha(imagemUrl)}
      />
    )
  }

  return (
    <span className={classes} aria-hidden="true">
      {initials}
    </span>
  )
}

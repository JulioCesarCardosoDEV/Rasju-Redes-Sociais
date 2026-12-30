import type { ReactNode } from 'react'

import styles from './TextoModal.module.css'

interface TextoModalProps {
  children: ReactNode
}

export function TextoModal({ children }: TextoModalProps) {
  return <p className={styles.texto}>{children}</p>
}

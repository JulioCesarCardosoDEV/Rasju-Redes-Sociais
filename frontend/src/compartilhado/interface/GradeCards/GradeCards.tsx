import type { ReactNode } from 'react'

import styles from './GradeCards.module.css'

interface GradeCardsProps {
  children: ReactNode
  unidaAoTopo?: boolean
}

export function GradeCards({ children, unidaAoTopo = false }: GradeCardsProps) {
  return (
    <ul className={`${styles.root} ${unidaAoTopo ? styles.unida : ''}`} data-unida={unidaAoTopo || undefined}>
      {children}
    </ul>
  )
}

import { Outlet } from 'react-router'

import { BarraLateral } from '@/widgets/barra-lateral'

import styles from './LayoutAplicativo.module.css'

/** Estrutura comum a todas as telas: barra lateral + área de conteúdo (a página da rota atual). */
export function LayoutAplicativo() {
  return (
    <div className={styles.root}>
      <BarraLateral />
      <main className={styles.content}>
        <Outlet />
      </main>
    </div>
  )
}

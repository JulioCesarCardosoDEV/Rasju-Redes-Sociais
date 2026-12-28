import { Outlet } from 'react-router'

import { BarraLateral } from '@/widgets/barra-lateral'

import styles from './LayoutAplicativo.module.css'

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

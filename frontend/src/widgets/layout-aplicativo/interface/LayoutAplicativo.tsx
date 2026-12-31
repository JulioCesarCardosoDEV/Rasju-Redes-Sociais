import { Outlet } from 'react-router'

import { BarraLateral } from '@/widgets/barra-lateral'

import { FundoLinhas } from './FundoLinhas'
import styles from './LayoutAplicativo.module.css'

export function LayoutAplicativo() {
  return (
    <div className={styles.root}>
      <BarraLateral />
      <div className={styles.area}>
        <FundoLinhas />
        <main className={styles.content}>
          <Outlet />
        </main>
      </div>
    </div>
  )
}

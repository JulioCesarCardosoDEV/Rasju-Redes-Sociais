import { Outlet } from 'react-router'

import { Sidebar } from '@/widgets/sidebar'

import styles from './AppLayout.module.css'

/** Estrutura comum a todas as telas: barra lateral + área de conteúdo (a página da rota atual). */
export function AppLayout() {
  return (
    <div className={styles.root}>
      <Sidebar />
      <main className={styles.content}>
        <Outlet />
      </main>
    </div>
  )
}

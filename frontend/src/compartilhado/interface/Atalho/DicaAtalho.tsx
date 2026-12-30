import type { Atalho } from './atalhos'
import styles from './DicaAtalho.module.css'
import { useAtalhosAtivos } from './preferenciaAtalhos'

export function DicaAtalho({ atalho }: { atalho: Atalho }) {
  const ativos = useAtalhosAtivos()
  if (!ativos) return null

  return (
    <kbd className={styles.root} aria-hidden="true">
      {atalho.teclas}
    </kbd>
  )
}

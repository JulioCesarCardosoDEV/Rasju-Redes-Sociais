import styles from './DicaAtalho.module.css'

export function DicaAtalho({ teclas }: { teclas: string }) {
  return (
    <kbd className={styles.root} aria-hidden="true">
      {teclas}
    </kbd>
  )
}

import styles from './Carregando.module.css'

interface CarregandoProps {
  texto?: string
}

export function Carregando({ texto = 'Carregando…' }: CarregandoProps) {
  return (
    <div className={styles.root} role="status" aria-live="polite">
      <span className={styles.spinner} aria-hidden="true" />
      <p className={styles.texto}>{texto}</p>
    </div>
  )
}

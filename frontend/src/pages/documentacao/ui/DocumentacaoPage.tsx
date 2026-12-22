import styles from './DocumentacaoPage.module.css'

/** Mostra a documentação HTML gerada a partir da pasta docs/ (ver scripts/build-docs.mjs). */
export function DocumentacaoPage() {
  return (
    <iframe
      className={styles.frame}
      src="/docs/index.html"
      title="Documentação do sistema"
    />
  )
}

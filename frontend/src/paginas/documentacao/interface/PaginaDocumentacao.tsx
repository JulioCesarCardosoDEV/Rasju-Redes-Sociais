import styles from './PaginaDocumentacao.module.css'

/** Mostra a documentação HTML gerada a partir da pasta docs/ (ver scripts/build-docs.mjs). */
export function PaginaDocumentacao() {
  return (
    <iframe
      className={styles.frame}
      src="/docs/index.html"
      title="Documentação do sistema"
    />
  )
}

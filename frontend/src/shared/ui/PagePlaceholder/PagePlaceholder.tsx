import styles from './PagePlaceholder.module.css'

interface PagePlaceholderProps {
  title: string
}

/** Conteúdo provisório das telas que ainda não foram construídas. */
export function PagePlaceholder({ title }: PagePlaceholderProps) {
  return (
    <section className={styles.root}>
      <h1 className={styles.title}>{title}</h1>
      <p className={styles.text}>Esta tela ainda será construída.</p>
    </section>
  )
}

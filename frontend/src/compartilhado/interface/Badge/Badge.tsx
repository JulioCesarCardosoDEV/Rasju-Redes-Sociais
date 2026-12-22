import styles from './Badge.module.css'

interface BadgeProps {
  children: React.ReactNode
}

/** Etiqueta pequena com um valor (ex.: contador). Não sabe o que está contando. */
export function Badge({ children }: BadgeProps) {
  return <span className={styles.badge}>{children}</span>
}

import { ArrowRight, Sparkle } from 'lucide-react'

import { URL_CENTRAL_AJUDA } from '@/compartilhado/configuracao'

import styles from './CartaoAjuda.module.css'

export function CartaoAjuda() {
  return (
    <aside className={styles.root}>
      <Sparkle size={16} className={styles.icon} />
      <h3 className={styles.title}>Conexões que vão além.</h3>
      <p className={styles.text}>Uma boa presença começa com uma boa estratégia.</p>
      <a href={URL_CENTRAL_AJUDA} target="_blank" rel="noreferrer" className={styles.link}>
        Explore a central de ajuda
        <ArrowRight size={12} />
      </a>
    </aside>
  )
}

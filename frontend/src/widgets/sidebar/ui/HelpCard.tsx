import { ArrowRight, Sparkle } from 'lucide-react'

import { HELP_CENTER_URL } from '@/shared/config'

import styles from './HelpCard.module.css'

export function HelpCard() {
  return (
    <aside className={styles.root}>
      <Sparkle size={16} className={styles.icon} />
      <h3 className={styles.title}>Conexões que vão além.</h3>
      <p className={styles.text}>Uma boa presença começa com uma boa estratégia.</p>
      <a href={HELP_CENTER_URL} target="_blank" rel="noreferrer" className={styles.link}>
        Explore a central de ajuda
        <ArrowRight size={12} />
      </a>
    </aside>
  )
}

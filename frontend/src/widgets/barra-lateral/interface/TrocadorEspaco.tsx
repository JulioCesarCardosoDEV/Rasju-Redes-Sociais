import { ChevronDown } from 'lucide-react'

import { Avatar } from '@/compartilhado/interface'

import styles from './TrocadorEspaco.module.css'

interface WorkspaceSwitcherProps {
  name: string
  description: string
  initials: string
}

export function TrocadorEspaco({ name, description, initials }: WorkspaceSwitcherProps) {
  return (
    <button type="button" className={styles.root} aria-label={`Espaço de trabalho: ${name}`}>
      <Avatar initials={initials} variant="workspace" />
      <span className={styles.text}>
        <span className={styles.name}>{name}</span>
        <span className={styles.description}>{description}</span>
      </span>
      <ChevronDown size={16} className={styles.chevron} />
    </button>
  )
}

import { ChevronRight } from 'lucide-react'

import { Avatar } from '@/shared/ui'

import styles from './UserMenu.module.css'

interface UserMenuProps {
  name: string
  accountType: string
  initials: string
}

export function UserMenu({ name, accountType, initials }: UserMenuProps) {
  return (
    <button type="button" className={styles.root} aria-label={`Conta de ${name}`}>
      <Avatar initials={initials} variant="user" />
      <span className={styles.text}>
        <span className={styles.name}>{name}</span>
        <span className={styles.type}>{accountType}</span>
      </span>
      <ChevronRight size={16} className={styles.chevron} />
    </button>
  )
}

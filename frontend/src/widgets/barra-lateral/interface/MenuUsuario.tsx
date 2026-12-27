import { ChevronRight } from 'lucide-react'
import { NavLink } from 'react-router'

import { ROTAS } from '@/compartilhado/configuracao'
import { Avatar } from '@/compartilhado/interface'

import styles from './MenuUsuario.module.css'

interface UserMenuProps {
  name: string
  accountType: string
  initials: string
  imagemUrl?: string | null
}

/** Leva para o perfil. */
export function MenuUsuario({ name, accountType, initials, imagemUrl }: UserMenuProps) {
  return (
    <NavLink
      to={ROTAS.perfil}
      className={({ isActive }) => `${styles.root} ${isActive ? styles.active : ''}`}
      aria-label={`Perfil de ${name}`}
    >
      <Avatar initials={initials} variant="user" imagemUrl={imagemUrl} />
      <span className={styles.text}>
        <span className={styles.name}>{name}</span>
        <span className={styles.type}>{accountType}</span>
      </span>
      <ChevronRight size={16} className={styles.chevron} />
    </NavLink>
  )
}

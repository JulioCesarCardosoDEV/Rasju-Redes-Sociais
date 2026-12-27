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
  recolhido?: boolean
}

/** Leva para o perfil. Recolhido, mostra só o avatar. */
export function MenuUsuario({ name, accountType, initials, imagemUrl, recolhido = false }: UserMenuProps) {
  return (
    <NavLink
      to={ROTAS.perfil}
      className={({ isActive }) =>
        `${styles.root} ${isActive ? styles.active : ''} ${recolhido ? styles.recolhido : ''}`
      }
      aria-label={`Perfil de ${name}`}
      title={recolhido ? name : undefined}
    >
      <Avatar initials={initials} variant="user" imagemUrl={imagemUrl} />
      <span className={`${styles.text} ${recolhido ? styles.textoOculto : ''}`}>
        <span className={styles.name}>{name}</span>
        <span className={styles.type}>{accountType}</span>
      </span>
      <ChevronRight size={16} className={`${styles.chevron} ${recolhido ? styles.textoOculto : ''}`} />
    </NavLink>
  )
}

import { NavLink } from 'react-router'

import { Badge } from '@/compartilhado/interface'

import type { ComponenteIcone } from '../modelo/navegacao'
import styles from './ItemBarraLateral.module.css'

interface BaseProps {
  icon: ComponenteIcone
  label: string
  badge?: number
  trailing?: React.ReactNode
}

/**
 * Item da barra lateral. O tipo de elemento depende da prop:
 * - `to`: link interno (NavLink, marca o item ativo)
 * - `href`: link externo
 * - nenhuma: botão
 */
type ItemBarraLateralProps = BaseProps &
  (
    | { to: string; href?: never }
    | { href: string; to?: never }
    | { to?: never; href?: never }
  )

export function ItemBarraLateral({ icon: Icon, label, badge, trailing, to, href }: ItemBarraLateralProps) {
  const content = (
    <>
      <Icon size={18} className={styles.icon} />
      <span className={styles.label}>{label}</span>
      {badge !== undefined && <Badge>{badge}</Badge>}
      {trailing}
    </>
  )

  if (to) {
    return (
      <NavLink
        to={to}
        className={({ isActive }) => `${styles.item} ${isActive ? styles.active : ''}`}
      >
        {content}
      </NavLink>
    )
  }

  if (href) {
    return (
      <a href={href} target="_blank" rel="noreferrer" className={styles.item}>
        {content}
      </a>
    )
  }

  return (
    <button type="button" className={styles.item}>
      {content}
    </button>
  )
}

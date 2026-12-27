import { NavLink } from 'react-router'

import { Badge } from '@/compartilhado/interface'

import type { ComponenteIcone } from '../dados/navegacao'
import styles from './ItemBarraLateral.module.css'

interface BaseProps {
  icon: ComponenteIcone
  label: string
  badge?: number
  trailing?: React.ReactNode
  /** Barra recolhida: mostra só o ícone (o nome vira dica ao passar o mouse). */
  recolhido?: boolean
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

export function ItemBarraLateral({
  icon: Icon,
  label,
  badge,
  trailing,
  recolhido = false,
  to,
  href,
}: ItemBarraLateralProps) {
  const content = (
    <>
      <Icon size={18} className={styles.icon} />
      <span className={recolhido ? styles.textoOculto : styles.label}>{label}</span>
      {badge !== undefined && (
        <span className={recolhido ? styles.textoOculto : styles.extra}>
          <Badge>{badge}</Badge>
        </span>
      )}
      {trailing && <span className={recolhido ? styles.textoOculto : styles.extra}>{trailing}</span>}
    </>
  )

  const classe = `${styles.item} ${recolhido ? styles.recolhido : ''}`
  const dica = recolhido ? label : undefined

  if (to) {
    return (
      <NavLink
        to={to}
        title={dica}
        className={({ isActive }) => `${classe} ${isActive ? styles.active : ''}`}
      >
        {content}
      </NavLink>
    )
  }

  if (href) {
    return (
      <a href={href} target="_blank" rel="noreferrer" title={dica} className={classe}>
        {content}
      </a>
    )
  }

  return (
    <button type="button" title={dica} className={classe}>
      {content}
    </button>
  )
}

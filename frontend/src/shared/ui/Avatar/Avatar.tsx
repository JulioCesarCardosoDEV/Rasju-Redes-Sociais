import styles from './Avatar.module.css'

interface AvatarProps {
  initials: string
  /** "workspace": quadrado arredondado. "user": círculo. */
  variant?: 'workspace' | 'user'
}

export function Avatar({ initials, variant = 'user' }: AvatarProps) {
  return (
    <span className={`${styles.avatar} ${styles[variant]}`} aria-hidden="true">
      {initials}
    </span>
  )
}

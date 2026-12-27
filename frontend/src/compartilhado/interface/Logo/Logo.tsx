import { useId } from 'react'

import styles from './Logo.module.css'

interface LogoProps {
  size?: number
  /** Mostra só a marca, sem o nome ao lado (usado com a barra lateral recolhida). */
  apenasMarca?: boolean
}

/*
  Logo do Rasju Redes Sociais: quadrado arredondado da marca, com uma moldura fina
  vazada por dentro e o "R" vazado no centro (as partes vazadas mostram o fundo).
  Ao lado vem o nome da marca.
*/
export function Logo({ size = 40, apenasMarca = false }: LogoProps) {
  // useId devolve caracteres (":r0:") que não servem como id de SVG
  const idMascara = `logo-${useId().replace(/[^a-zA-Z0-9]/g, '')}`

  return (
    <div className={styles.root}>
      <svg width={size} height={size} viewBox="0 0 40 40" fill="none" aria-hidden="true">
        <defs>
          <mask id={idMascara}>
            <rect width="40" height="40" fill="#fff" />
            <rect x="3.2" y="3.2" width="33.6" height="33.6" rx="5" stroke="#000" strokeWidth="1.6" />
            <g stroke="#000" strokeWidth="4.2" fill="none">
              <path d="M14.5 10.9V29.1" />
              <path d="M14.5 13H19.5C22.8 13 24.5 14.6 24.5 17C24.5 19.4 22.8 21 19.5 21H14.5" />
              <path d="M19.5 21L25.5 29.1" />
            </g>
          </mask>
        </defs>
        <rect width="40" height="40" rx="9" fill="var(--color-brand)" mask={`url(#${idMascara})`} />
      </svg>

      <div className={`${styles.texto} ${apenasMarca ? styles.textoOculto : ""}`}>
        <span className={styles.nome}>Rasju</span>
        <span className={styles.subtitulo}>Redes Sociais</span>
      </div>
    </div>
  )
}
